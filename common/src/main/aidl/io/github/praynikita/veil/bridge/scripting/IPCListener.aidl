package io.github.praynikita.veil.bridge.scripting;


interface IPCListener {
    void onMessage(in String[] args);
}