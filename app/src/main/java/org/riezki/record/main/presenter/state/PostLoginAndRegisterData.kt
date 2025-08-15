package org.riezki.record.main.presenter.state

data class PostLoginAndRegisterData(
    val username: String,
    val password: String,
    val deviceName: String,
    val serialNumber: String,
    val latitude: String,
    val longitude: String
)
