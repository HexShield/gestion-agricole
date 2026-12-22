package com.agri.culture.client;

/** Un service appele ne repond pas (panne, delai depasse ou disjoncteur ouvert). */
public class ServiceIndisponibleException extends RuntimeException {

    public ServiceIndisponibleException(String message, Throwable cause) {
        super(message, cause);
    }
}
