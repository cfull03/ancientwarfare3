package com.chrisfull03.ancientwarfare3.core.util;

@FunctionalInterface
public interface TriFunction<K, V, S, R> {
	R apply(K k, V v, S s);
}
