# JVM troubleshooting lab

> Early stage: one broken service and one minimal Java agent so far.

Small Java services that break on purpose, to be diagnosed using only the tools that
ship with the JDK: `jcmd`, `jstat`, `jstack`, `jmap`, GC logs and heap dumps.
There is also a first [Java agent](#java-agent-jar-injection), a jar that is injected into a running JVM.

The idea is to practice the way it happens at work: someone reports a **symptom**
("the service is slow", "it crashed"), and I have to find the **cause** from the
running JVM, without starting from the source code.

## Requirements

- Linux
- JDK 21 (`jdk21-openjdk` on Arch); the JRE alone does not include the diagnostic tools
- `curl`

## How to run a case

```bash
bash scripts/run.sh 1                         # terminal 1: start the service
bash scripts/load.sh 8081 /report 300 0.05    # terminal 2: send traffic
jcmd                                     # terminal 3: find the PID and start investigating
```

## Cases

| # | Ticket (what the "user" reports) | Status |
|---|---|---|
| 1 | "The report service gets slower and slower and then stops answering." | in progress |

Investigation notes will go in a `notes/` folder as each case is solved.

## Toolbox

| Question | Command |
|---|---|
| Which JVMs are running? | `jcmd` |
| How is the heap doing right now? | `jstat -gcutil <pid> 1000` |
| What is using the memory? | `jcmd <pid> GC.class_histogram` |
| What are the threads doing? | `jcmd <pid> Thread.print` |
| Save the heap for later analysis | `jcmd <pid> GC.heap_dump /tmp/heap.hprof` |
| Which flags is the JVM using? | `jcmd <pid> VM.flags` |

## Java agent (jar injection)

A Java agent is a jar that runs inside another Java program, through the official
`java.lang.instrument` API. This one only observes: it registers (prints) the application
classes the JVM has loaded, and does not change any bytecode.

```bash
bash scripts/build-agent.sh
```

**Option 1: load the jar at startup**

```bash
java -javaagent:agent/build/agent.jar -cp agent/build DemoApp
```

**Option 2: inject the jar into a JVM that is already running**

```bash
java -cp agent/build DemoApp                              # terminal 1: prints its PID
java -cp agent/build Inject <pid> agent/build/agent.jar   # terminal 2
```

Output in terminal 1 after the injection (JDK 21 also prints a warning about dynamic agents):

```
[agent 19:31:03] agent loaded, mode=attach, pid=778613
[agent 19:31:03] already loaded: DemoApp
[agent 19:31:19] new class: DemoApp$LateClass (370 bytes)
LateClass is in use
```

| File | What it does |
|---|---|
| `agent/src/RegisterAgent.java` | The agent: `premain` (startup) and `agentmain` (injection) |
| `agent/src/Inject.java` | Attaches to a PID and loads the jar |
| `agent/src/DemoApp.java` | Target program, loads a new class after 20 seconds |
| `agent/manifest.txt` | Tells the JVM which class is the agent |
