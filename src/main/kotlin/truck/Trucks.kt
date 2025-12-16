package org.example.truck

object Trucks {
    // Map(марка, грузоподъемность)
    private val truckTypes = listOf(
        "Volvo" to 1_000,
        "Scania" to 1_300,
        "Daf" to 1_500,
        "Man" to 1_700
    )

    // Функция получения случайного грузовика
    fun getRandomTruck(): AbstractTruck {
        val (name, capacity) = truckTypes.random()
        return object : AbstractTruck() {
            override var name = name
            override val capacity = capacity
        }
    }

    // Функция для получения грузовика с минимальной грузоподъемностью
    fun getTwoRandomTruckWithMinCapacity(): AbstractTruck {
        val (name, capacity) = truckTypes.sortedBy { it.second }.take(2).random()
        return object : AbstractTruck() {
            override var name = name
            override val capacity = capacity
        }
    }
}