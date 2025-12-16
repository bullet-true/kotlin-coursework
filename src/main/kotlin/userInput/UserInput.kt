package org.example.userInput

fun getUserInput(): Int {
    var userInput: Int
    do {
        println("Введите число")
        userInput = readln().toIntOrNull() ?: -1
        if (userInput < 0) {
            println("Ошибка ввода, введено не число, или число меньше нуля")
        }
    } while (userInput < 0)
    return userInput
}