package pe.edu.upc.sems.alerts

import org.junit.Assert.assertEquals
import org.junit.Test
import pe.edu.upc.sems.alerts.domain.model.AlertSeverity
import pe.edu.upc.sems.alerts.domain.model.AlertType

class TipoDeAlertaTest {
    @Test
    fun `el aviso de demanda no se confunde con un umbral`() {
        assertEquals(AlertType.DEMAND, AlertType.from("DEMAND"))
        assertEquals(AlertType.THRESHOLD, AlertType.from("THRESHOLD"))
    }

    @Test
    fun `la severidad info del aviso de demanda es la mas baja`() {
        assertEquals(AlertSeverity.LOW, AlertSeverity.from("info"))
        assertEquals(AlertSeverity.MEDIUM, AlertSeverity.from("warning"))
        assertEquals(AlertSeverity.HIGH, AlertSeverity.from("critical"))
    }
}
