package com.ipn.upiicsa.moneytrack

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun calculoPorcentajePresupuesto_esCorrecto() {
        val presupuesto = 5000.0
        val gastado = 4000.0
        val porcentaje = ((gastado / presupuesto) * 100).toInt()
        assertEquals(80, porcentaje)
        assertTrue(porcentaje >= 80)
    }

    @Test
    fun validacionMontoPositivo_funciona() {
        val montoInvalido = -50.0
        val montoValido = 120.50
        assertTrue(montoInvalido <= 0.0)
        assertTrue(montoValido > 0.0)
    }
}
