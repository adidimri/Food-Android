package com.adidimri.foody.testing

/** Reads a file from src/test/resources. */
fun readResource(name: String): String =
    checkNotNull(object {}.javaClass.classLoader?.getResource(name)) { "Missing test resource $name" }.readText()
