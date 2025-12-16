package org.example.truck

import kotlinx.coroutines.*
import kotlinx.coroutines.channels.*

// Генератор грузовиков
object Generator {
    private val scope = CoroutineScope(Job() + Dispatchers.Default)
    val unloadChannel = Channel<AbstractTruck>() // грузовики на разгрузку
    val uploadChannel = Channel<AbstractTruck>() // грузовики на загрузку

    // Генерация грузовиков с товарами для разгрузки
    fun generateTrucksForUnload(n: Int) {
        scope.launch {
            repeat(n) {
                delay(100)
                val randomTruck = Trucks.getRandomTruck()
                randomTruck.generateGoods() // добавляем товаров в грузовик
                randomTruck.name += "\u21E9" + "${it + 1}" // добавляем порядковый номер сгенерированного грузовика для наглядности
                unloadChannel.send(randomTruck)
            }
            unloadChannel.close()
        }
    }

    // Генерация пустых грузовиков на загрузку (два с минимальной грузоподъемностью)
    fun generateTrucksForUpload(n: Int) {
        scope.launch {
            repeat(n) {
                delay(200)
                val randomTruck = Trucks.getTwoRandomTruckWithMinCapacity()
                randomTruck.name += "\u21E7" + "${it + 1}" // добавляем порядковый номер сгенерированного грузовика для наглядности
                uploadChannel.send(randomTruck)
            }
            uploadChannel.close()
        }
    }
}