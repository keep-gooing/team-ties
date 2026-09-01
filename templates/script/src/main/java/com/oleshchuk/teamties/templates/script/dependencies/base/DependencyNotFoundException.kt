package com.oleshchuk.teamties.templates.script.dependencies.base

class DependencyNotFoundException(
    name: String
) : Exception("Dependency '$name' does not exist.")
