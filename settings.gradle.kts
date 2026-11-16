rootProject.name = "MobShowdown"

// Compile-only copies of the two APIs MobShowdown calls, so it builds without MobSquad's or Mayor's jars. Never shipped:
// at run time the real classes come from MobSquad (required) and Mayor (optional).
include("mobsquad-api-stub", "mayor-api-stub")
project(":mobsquad-api-stub").projectDir = file("stub/mobsquad-api")
project(":mayor-api-stub").projectDir = file("stub/mayor-api")
