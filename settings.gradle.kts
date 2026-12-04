rootProject.name = "MobbitMoshpit"

// Compile-only copies of the two APIs MobbitMoshpit calls, so it builds without Mobbits' or Posse's jars. Never shipped:
// at run time the real classes come from Mobbits (required) and Posse (optional).
include("mobbits-api-stub", "posse-api-stub")
project(":mobbits-api-stub").projectDir = file("stub/mobbits-api")
project(":posse-api-stub").projectDir = file("stub/posse-api")
