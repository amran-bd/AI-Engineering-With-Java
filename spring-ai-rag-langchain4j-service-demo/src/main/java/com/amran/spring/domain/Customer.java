package com.amran.spring.domain;

import java.util.Set;

public record Customer(String id, String name, String homeCountry, Set<String> knownDevices, double averageTransaction) {}
