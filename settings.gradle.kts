rootProject.name = "MobShowdown"

// Compile-only copies of the two APIs MobShowdown calls, so it builds without MobSquad's or Posse's jars. Never shipped:
// at run time the real classes come from MobSquad (required) and Posse (optional).
include("mobsquad-api-stub", "posse-api-stub")
project(":mobsquad-api-stub").projectDir = file("stub/mobsquad-api")
project(":posse-api-stub").projectDir = file("stub/posse-api")
