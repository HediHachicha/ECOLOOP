package com.ecoloop.ecoloop.service;


public interface Verifiable {

    /** @return true si l'objet est conforme, false sinon. */
    boolean verifierConformite();

    /** @return la raison du refus (null si tout est conforme). */
    String getMotifRefus();
}