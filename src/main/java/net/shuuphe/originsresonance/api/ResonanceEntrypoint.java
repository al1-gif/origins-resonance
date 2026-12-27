package net.shuuphe.originsresonance.api;

public interface ResonanceEntrypoint {
    /**
     * called once at startup, on client and server. register your items here.
     */
    void onResonanceInitialize();
}