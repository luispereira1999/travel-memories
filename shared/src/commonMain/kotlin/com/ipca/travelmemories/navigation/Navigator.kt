package com.ipca.travelmemories.navigation

import androidx.navigation3.runtime.NavKey

/** Muda de ecrã alterando a pilha: o último elemento é o ecrã visível. */
class Navigator(private val backStack: MutableList<NavKey>) {

    /** Abre um ecrã. Ignora o segundo toque quando se carrega duas vezes seguidas no mesmo botão. */
    fun open(route: AppRoute) {
        if (backStack.lastOrNull() != route) backStack.add(route)
    }

    /** Volta ao ecrã anterior. No primeiro ecrã não faz nada, porque a pilha nunca pode ficar vazia. */
    fun back() {
        if (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
    }

    /** Troca o ecrã visível, para que "voltar" não regresse a ele. */
    fun replaceCurrent(route: AppRoute) {
        backStack[backStack.lastIndex] = route
    }

    /** Recomeça num ecrã, sem caminho de volta: ao entrar e ao terminar a sessão. */
    fun restartAt(route: AppRoute) {
        // Junta antes de tirar os outros, para a pilha nunca passar por vazia.
        backStack.add(route)
        while (backStack.size > 1) backStack.removeAt(0)
    }
}
