package distributionCenter

import kotlinx.coroutines.*
import org.example.goods.GoodType
import org.example.goods.Goods
import org.example.truck.AbstractTruck
import org.example.truck.Generator
import java.util.concurrent.ConcurrentHashMap

object DistributionCenter {
    private val warehouse = ConcurrentHashMap<Goods, Int>() // склад товаров Map{Товар, Количество}
    private val scope = CoroutineScope(Job() + Dispatchers.Default)

    // Функция разгрузки одного грузовика
    private suspend fun unloadTruck(truck: AbstractTruck) {
        var totalUnloadTime = 0L
        truck.listOfGoods.forEach { good ->
            delay(good.good.loadTime) // добавляем время разгрузки товара
            warehouse.merge(good, 1) { oldValue, newValue -> oldValue + newValue } // добавляем товар с грузовика на склад
            totalUnloadTime += good.good.loadTime
            println("Товар ${good.name} с грузовика ${truck.name} добавлен на склад. Время разгрузки: ${good.good.loadTime}")
        }
        println("\u2757Грузовик ${truck.name} полностью разгружен. Общее время разгрузки: $totalUnloadTime. Грузовик уезжает\u2757")
        printWarehouseStatus()
    }

    // Общий процесс разгрузки с учетом количества портов разгрузки
    suspend fun unloadProcess(n: Int) {
        Generator.generateTrucksForUnload(n)
        val jobs = mutableListOf<Job>()
        repeat(3) { // количество портов разгрузки: 3
            val job = scope.launch {
                for (truck in Generator.unloadChannel) {
                    unloadTruck(truck)
                }
            }
            jobs.add(job)
        }
        jobs.joinAll()
    }

    // Функция загрузки одного грузовика
    private suspend fun upLoadTruck(truck: AbstractTruck) {
        var totalUploadTime = 0L

        // Определяем тип товара для загрузки грузовика. В данном варианте берем товар, которого больше всего
        // Можно использовать функцию getRandomProductType() для выбора случайного типа товара.
        val goodTypeForLoad = getMostAbundantProductType()
        println("\u26DF На склад подъехал грузовик ${truck.name} для загрузки товаром, типа $goodTypeForLoad \u26DF")

        // если склад пустой, то грузовик не обрабатывается и происходит выход из функции
        if (goodTypeForLoad == null) {
            println("На складе нет товаров нужного типа для загрузки грузовика ${truck.name}. Грузовик уезжает.")
            return
        }

        // пока загрузка грузовика меньше его грузоподъемности выполняем цикл
        while (truck.currentLoad < truck.capacity) {
            // проверяем наличие необходимого типа товара на складе (в данном случае - того товара, которого больше всего)
            if (!isGoodAvailable(goodTypeForLoad)) {
                println("\u2731 На складе нет товаров типа $goodTypeForLoad. Грузовик ${truck.name} ждет 5 секунд \u2731.")
                delay(5000)

                // Проверяем снова после задержки в 5 сек, если товара не появилось - грузовик уезжает
                if (!isGoodAvailable(goodTypeForLoad)) {
                    println("\u274C На складе не появилось нужного типа товара для грузовика ${truck.name} спустя 5 секунд ожидания. \u274C")
                    break
                }
                continue // если после 5 секунд ожидания товар появился, то пропускаем эту итерацию и запускаем новую после проверки условия
            }

            for ((good, _) in warehouse) {
                if (good.good.type == goodTypeForLoad) { // если нужный тип товара имеется
                    while (truck.currentLoad < truck.capacity && (warehouse[good] ?: 0) > 0) {
                        // то выполняем до тех пор, пока позволяет грузоподъемность и товар имеется в наличии
                        val currentWeightGood = good.good.weight
                        if (truck.currentLoad + currentWeightGood > truck.capacity) {
                            // если при добавлении товара грузоподъемность превышает - то выходим из цикла
                            break
                        }
                        // если условие грузоподъемности позволяет - продолжаем
                        truck.listOfGoods.add(good) // добавляем товар в грузовик
                        truck.currentLoad += currentWeightGood // и вес товара в текущую загрузку грузовика
                        warehouse.merge(good, 1) { oldValue, newValue -> oldValue - newValue } // уменьшаем количество товара на складе
                        totalUploadTime += good.good.loadTime
                        delay(good.good.loadTime) // добавляем время загрузки товара
                        println("Товар ${good.name} (${currentWeightGood} кг) загружен в грузовик ${truck.name} за время ${good.good.loadTime}. Текущая загрузка грузовика: ${truck.currentLoad} кг.")
                    }
                }
            }
        }
        println("\u2705 Грузовик ${truck.name} (грузоподъемность ${truck.capacity} кг) загружен товарами типа $goodTypeForLoad на ${truck.currentLoad} кг. Общее время загрузки: $totalUploadTime мс. Грузовик уезжает. \u2705")
        printWarehouseStatus()
    }

    // Общий процесс загрузки товаров со склада с учетом количества портов загрузки
    suspend fun uploadProcess(n: Int) {
        Generator.generateTrucksForUpload(n)
        val jobs = mutableListOf<Job>()
        repeat(5) { // количество портов загрузки: 5
            val job = scope.launch {
                for (truck in Generator.uploadChannel) {
                    upLoadTruck(truck)
                }
            }
            jobs.add(job)
        }
        jobs.joinAll()
    }

    // Получение типа товара, которого больше всего на складе
    private fun getMostAbundantProductType(): GoodType? {
        return warehouse.maxByOrNull { it.value }?.key?.good?.type
    }

    // Получение случайного типа товара для загрузки грузовика
    private fun getRandomProductType(): GoodType {
        return GoodType.entries.random()
    }

    // Проверка, есть ли товар нужного типа на складе
    private fun isGoodAvailable(goodTypeForLoad: GoodType): Boolean {
        return warehouse.any { it.key.good.type == goodTypeForLoad && it.value > 0 }
    }

    // Вывод в консоль всех товаров на складе
    private fun printWarehouseStatus() {
        val warehouseCloned = warehouse.toMap()
        println("------------ Всего товаров на складе -------------")
        for ((good, quantity) in warehouseCloned) {
            println("Товар - $good, количество: $quantity (общий вес: ${quantity * good.good.weight}).")
        }

        warehouseCloned.entries.sumOf { (goods, quantity) ->
            goods.good.weight * quantity
        }.also { totalWeight ->
            println("Общий вес товаров на складе: $totalWeight кг.")
        }
        println("--------------------------------------------------")

        println("Количество товаров на складе по типу:")
        warehouseCloned.entries
            .groupBy { it.key.good.type }
            .mapValues {
                it.value.fold(Pair(0, 0)) { acc, entry ->
                    Pair(acc.first + entry.value, acc.second + entry.value * entry.key.good.weight)
                }
            }
            .forEach { (type, quantityAndWeight) ->
                val (quantity, totalWeight) = quantityAndWeight
                println("Тип товара: $type, общее количество: $quantity, общий вес: $totalWeight.")
            }
        println("--------------------------------------------------")
    }
}