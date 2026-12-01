# Advent of Code

My [Advent of Code](https://adventofcode.com) solutions in Java 21, one Maven module per year.

```
advent-of-code/
├── pom.xml     parent: Java 21, library versions (Lombok, commons-lang3, Guava, Z3, JUnit 5)
├── common/     Day interface, Runner, generic InputReader - shared by 2026 and later
├── 2025/       2025 solutions, copied from advent-of-code-2025 (self-contained, own InputReader)
└── 2026/
    └── src/
        ├── main/java/org/aoc/y2026/App.java          runs a day
        ├── main/java/org/aoc/y2026/days/DayNN.java   one class per day
        ├── main/resources/inputs/                    dayNN_input.txt, dayNN_example.txt,
        │                                             dayNN_part01.txt, dayNN_part02.txt (not in git)
        └── test/java/org/aoc/y2026/days/DayNNTest    checks the example answers
```

## Java 21

The build refuses to run on an older JDK. Point the shell at JDK 21 for the current session
only (this does not change the system `JAVA_HOME`):

```powershell
# PowerShell
$env:JAVA_HOME = "$env:USERPROFILE\.jdks\azul-21.0.11"; $env:Path = "$env:JAVA_HOME\bin;$env:Path"
```

```bash
# Git Bash
export JAVA_HOME="$USERPROFILE/.jdks/azul-21.0.11"; export PATH="$JAVA_HOME/bin:$PATH"
```

In IntelliJ: open the root `pom.xml` as a project, then *File > Project Structure > SDK* = `azul-21`.

## Run

In IntelliJ, run `org.aoc.y2026.App` (program argument = the day; no argument runs the highest
implemented day).

From the command line:

```bash
mvn -q install -DskipTests                          # once, and again after changing common/
mvn -q -pl 2026 compile exec:java -Dexec.args=3     # run 2026 day 3
mvn -q -pl 2025 compile exec:java -Dexec.args=1     # run 2025 day 1
mvn test                                            # all example tests
```

## A new day

1. In `2026/src/main/resources/inputs/`, save:
   - `day03_input.txt`: your puzzle input
   - `day03_example.txt`: the example from the puzzle text (a second example, if any: `day03_example2.txt`)
   - `day03_part01.txt` and `day03_part02.txt`: the puzzle text of each part, for reference (the code doesn't read them)
2. Copy `Day01.java` to `Day03.java` and change the day number. `App` finds it by name; nothing
   else to register.
3. Copy `Day01Test.java` to `Day03Test.java` and fill in the example answers from the puzzle text.
   The test is skipped, not failed, while the example file or the answers are missing.

## A new year

1. Copy `2026/` to `2027/`, delete its days, rename the package `org.aoc.y2026` to `org.aoc.y2027`
   and the year in `App` (`Runner.run(2027, args)`).
2. Change `aoc-2026` to `aoc-2027` in `2027/pom.xml` and add `<module>2027</module>` to the root `pom.xml`.

## Inputs stay local

The Advent of Code author asks people not to publish puzzle inputs or puzzle text, so everything
under `*/src/main/resources/inputs/` is git-ignored (only `.gitkeep` is tracked). Each machine
downloads its own copy from `https://adventofcode.com/<year>/day/<n>/input`.
