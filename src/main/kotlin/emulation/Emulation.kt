package org.example.emulation

import distributionCenter.DistributionCenter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import org.example.userInput.getUserInput

suspend fun startEmulation() {
    val job1 =Job()
    val job2 = Job()
    val scope = CoroutineScope(Dispatchers.Default)

    println("Портов разгрузки - 3, портов загрузки - 5")
    println("Введите количество грузовиков, подъезжающих в распределительный центр, для РАЗГРУЗКИ:")
    val unloadTrackNumber = getUserInput()
    println("Введите количество грузовиков, подъезжающих в распределительный центр, для ЗАГРУЗКИ:")
    val uploadTrackNumber = getUserInput()

    scope.launch(job1) {
        DistributionCenter.unloadProcess(unloadTrackNumber)
    }

    scope.launch(job2) {
        DistributionCenter.uploadProcess(uploadTrackNumber)
    }

    job1.complete()
    job2.complete()
    job1.join()
    job2.join()
}