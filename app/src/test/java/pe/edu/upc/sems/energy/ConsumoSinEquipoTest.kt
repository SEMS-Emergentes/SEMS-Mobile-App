package pe.edu.upc.sems.energy

import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import pe.edu.upc.sems.energy.data.mapper.toDomain
import pe.edu.upc.sems.energy.data.remote.dto.ConsumptionDto

class ConsumoSinEquipoTest {
    private val json = Json { ignoreUnknownKeys = true; coerceInputValues = true; explicitNulls = false }

    @Test
    fun `la fila del consumo sin atribuir no rompe la lista y se descarta`() {
        // Asi responde el backend cuando hay lecturas sin equipo: la segunda fila no trae device_id.
        val cuerpo = """[
            {"device_id":"d1","total_kwh":3.6,"cost_estimate_soles":0.96},
            {"total_kwh":3.4,"cost_estimate_soles":0.91}
        ]"""
        val filas = json.decodeFromString<List<ConsumptionDto>>(cuerpo)
        val consumos = filas.mapNotNull { it.toDomain() }

        assertEquals(listOf("d1"), consumos.map { it.deviceId })
        assertNull(filas[1].toDomain())
    }
}
