package br.com.nexdom.desafio.utils;

public interface EnumLabelValue {

    String getLabel();

    default boolean matches(String rawValue) {
        return getLabel().equalsIgnoreCase(rawValue.trim());
    }
}
