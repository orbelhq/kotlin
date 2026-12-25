plugins {
    id("com.orbelhq.orbel") version "0.1.0-alpha.10"
}

// The package that every source of the project starts with: app.users is the folder src/main/kotlin/users.
// To rename it: ./orbel package com.acme.shop
group = "app"

dependencies {
    // SQLite needs nothing. For another DATABASE_URL, keep the driver of its database:
    // runtimeOnly("org.postgresql:postgresql:42.7.15")
    // runtimeOnly("com.mysql:mysql-connector-j:26.10.0")
}
