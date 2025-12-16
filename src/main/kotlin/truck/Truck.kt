package org.example.truck

import org.example.goods.Goods
import kotlin.random.Random

abstract class AbstractTruck {
    abstract var name: String  // делаем var чтобы в дальнейшем присваивать порядковый номер сгенерированному грузовику через #
    abstract val capacity: Int
    var currentLoad = 0 // текущая загрузка грузовика
    val listOfGoods = mutableListOf<Goods>()

    // Функция генерации товаров
    fun generateGoods() {
        // Случайно выбираем какими товарами будет заполнен грузовик (пищевыми или остальными)
        val goodsToAdd = if (Random.nextBoolean()) Goods.foodGoods else Goods.nonFoodGoods

        // Генерируем случайный процент загрузки от 0% до 100%
        val loadPercentage = Random.nextDouble(0.0, 1.0)

        // Вычисляем общий вес загрузки грузовика на основе процента загрузки и вместимости грузовика.
        val totalLoad = (loadPercentage * capacity).toInt()
        println("Заполнение грузовика $name товаром на ${(loadPercentage * 100).toInt()}% (${totalLoad} кг)")

        while (currentLoad < totalLoad) {
            val goodToAdd = goodsToAdd.random()
            if (currentLoad + goodToAdd.good.weight <= totalLoad) {
                listOfGoods.add(goodToAdd)
                currentLoad += goodToAdd.good.weight
                println("Товар ${goodToAdd.name} сгенерирован в грузовике $name (${goodToAdd.good.weight} кг)")
            } else {
                println("\u2B50 Сгенерированный грузовик $name заполнен товаром, весом $currentLoad кг. из $capacity кг. \u2B50 \n")
                break
            }
        }
    }
}