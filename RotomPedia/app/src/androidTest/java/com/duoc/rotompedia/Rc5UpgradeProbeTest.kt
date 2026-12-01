package com.duoc.rotompedia

import android.system.Os
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.duoc.rotompedia.di.AppContainer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.flow.first
import com.duoc.rotompedia.data.local.Usuario
import com.duoc.rotompedia.data.local.EquipoPokemon
import com.duoc.rotompedia.data.local.MiembroEquipo
import com.duoc.rotompedia.data.local.PokemonFavorito
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.security.MessageDigest

/** Same-signature instrumentation against the actual installed release, before/after install -r. */
@RunWith(AndroidJUnit4::class)
class Rc5UpgradeProbeTest {
    @Test fun releaseUpgradePreservesLocalRecordsAndPreferences() = runBlocking(Dispatchers.IO) {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val context = instrumentation.targetContext
        val phase = InstrumentationRegistry.getArguments().getString("upgradePhase")
        require(phase in setOf("prepare", "before", "after"))
        @Suppress("DEPRECATION")
        val info = context.packageManager.getPackageInfo(context.packageName, 0)
        @Suppress("DEPRECATION")
        val version = info.versionCode
        if (phase == "prepare") {
            assertEquals(30605, version)
            val database = AppContainer.get(context).database
            val username = "rc5_upgrade_qa_20261201"
            if (database.usuarioDao().obtenerUsuarioPorNombre(username) == null) {
                database.usuarioDao().insertarUsuario(Usuario(nombreUsuario = username,
                    correo = "$username@example.invalid", contrasena = "Local-upgrade-QA-30605"))
            }
            if (database.equipoDao().obtenerEquiposPorUsuario(username).first().none { it.equipo.nombre == "RC5_Upgrade_Preservar" }) {
                val id = database.equipoDao().insertarEquipo(EquipoPokemon(usuario = username, nombre = "RC5_Upgrade_Preservar"))
                assertTrue(database.equipoDao().guardarMiembro(username, MiembroEquipo(equipoId = id, pokemonId = 1,
                    nombre = "Bulbasaur", spriteUrl = "", tipo1 = "grass", tipo2 = "poison", slot = 0,
                    hp = 45, attack = 49, defense = 49, specialAttack = 65, specialDefense = 65, speed = 45,
                    level = 50, evHp = 252, evSpa = 252, evSpd = 4, move1 = "Solar Beam"), true))
            }
            if (database.favoritoDao().obtenerPorId(username, 1) == null) {
                database.favoritoDao().agregarFavorito(PokemonFavorito(username, 1, "Bulbasaur"))
            }
            return@runBlocking
        }
        assertEquals(if (phase == "before") 30604 else 30605, version)
        val state = JSONObject().put("firstInstallTime", info.firstInstallTime)
            .put("dataInode", Os.stat(context.applicationInfo.dataDir).st_ino)
        val db = AppContainer.get(context).database.openHelper.readableDatabase
        listOf("usuarios", "equipos", "miembros_equipo", "favoritos").forEach { table ->
            val rows = mutableListOf<String>()
            db.query("SELECT * FROM `$table`").use { cursor ->
                while (cursor.moveToNext()) rows += (0 until cursor.columnCount).joinToString("|") {
                    if (cursor.isNull(it)) "<null>" else cursor.getString(it)
                }
            }
            assertTrue("Seeded upgrade must include $table, not only an empty database", rows.isNotEmpty())
            val hash = MessageDigest.getInstance("SHA-256").digest(rows.sorted().joinToString("\n").toByteArray())
                .joinToString("") { "%02x".format(it) }
            state.put("$table-count", rows.size).put("$table-sha256", hash)
        }
        listOf("rotompedia_prefs" to "logged_in_user", "rotom_theme_prefs" to "rotom_form",
            "rotom_appearance_prefs" to "appearance_mode").forEach { (store, key) ->
            val value = context.getSharedPreferences(store, 0).getString(key, "<unset>")
            // Only hashes of preference values are retained in distributable evidence.
            state.put(store, MessageDigest.getInstance("SHA-256").digest(value!!.toByteArray())
                .joinToString("") { "%02x".format(it) })
        }
        val directory = File(context.getExternalFilesDir(null), "rc5-upgrade").apply { mkdirs() }
        val baseline = File(directory, "before.json")
        if (phase == "before") baseline.writeText(state.toString(2))
        else {
            val before = JSONObject(baseline.readText())
            state.keys().forEach { key -> assertEquals("Preserved $key across release 30604→30605", before.get(key).toString(), state.get(key).toString()) }
            File(directory, "after.json").writeText(state.toString(2))
            File(directory, "result.txt").writeText("PASS: release 30604 to release 30605; accounts, teams, complete member values/moves, favorites, session/form/appearance, first install time and data inode unchanged.\n")
        }
    }
}
