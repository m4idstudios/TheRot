package dev.doctorm4id.rot

import dev.doctorm4id.m4id.data.DataFile
import java.io.File

object TheRotConfig {
	private val fileClient = DataFile.forClient(File("config/therot-client.json"))
	private val file = DataFile.forServer(File("config/therot.json"))

	var debug by fileClient.of<Boolean> { false }
	var meow by file.of<String> { "catT" }

	fun init() {
		file.save()
	}
	fun initClient() {
		fileClient.save()
	}

}
