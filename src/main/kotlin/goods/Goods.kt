package org.example.goods

// Для каждого типа по 2 категории
enum class Goods(val good: Good) {
    FRIDGE(Good(70, 110, GoodType.LARGE_SIZED)),
    WASHER(Good(50, 90, GoodType.LARGE_SIZED)),

    MICROWAVE_OVEN(Good(15, 60, GoodType.MEDIUM_SIZED)),
    TV(Good(30, 80, GoodType.MEDIUM_SIZED)),

    LAPTOP(Good(2, 30, GoodType.SMALL_SIZED)),
    BOOK(Good(1, 10, GoodType.SMALL_SIZED)),

    MILK(Good(20, 60, GoodType.FOOD)),
    BREAD(Good(10, 40, GoodType.FOOD));

    // Выборка пищевых или непищевых товаров
    companion object {
        val foodGoods = Goods.entries.filter { it.good.type == GoodType.FOOD }
        val nonFoodGoods = Goods.entries.filterNot { it.good.type == GoodType.FOOD }
    }
}