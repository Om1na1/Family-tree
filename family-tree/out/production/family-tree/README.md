# Family Tree — In-memory Java CLI

## Overview
Small in-memory Family Tree CLI application (Java 17). Models Person, parent/child and marriage relationships, supports queries: ancestors, descendants, siblings, children, spouse. Enforces constraints: up to 2 parents, cycle prevention, marriage constraints, valid years. Uses Composite + Strategy + Factory patterns.

## Features
- Add person: `ADD_PERSON "Full Name" GENDER BIRTH [DEATH]`
- Link parent-child: `ADD_PARENT_CHILD P001 P002`
- Marry / Divorce: `MARRY P001 P002 YEAR`, `DIVORCE P001 YEAR`
- Query ancestors/descendants: `ANCESTORS P003 2`, `DESCENDANTS P003 2`
- Siblings: `SIBLINGS P003`
- Show: `SHOW P001` (one-line summary)
- Change traversal strategy: `SET_TRAVERSAL DFS|BFS`
- Change renderer: `SET_RENDERER LINE|INDENT`

## OOP Concepts & Patterns
- **Encapsulation:** All fields private; validated setters.
- **Inheritance/Polymorphism:** `Person` is abstract; `Adult` and `Minor` concrete subclasses — runtime choice via `PersonFactory`.
- **Interfaces/Abstraction:** `TraversalStrategy` (Strategy pattern), `Renderer` interface for output formats.
- **Composite Pattern:** `PersonNode` models a node with children — used by `FamilyTree.buildPersonNode(...)` for subtree operations or tree rendering.
- **Factory Pattern:** `PersonFactory` centralizes Person creation and uses `IdGenerator` for deterministic IDs.
- **Other:** `IdGenerator` is a simple synchronized generator.

## Constraints & Behavior
- No DB — all in-memory using `Map` and `Set`.
- Invalid operations throw `IllegalArgumentException` with clear messages.
- Up to 2 parents per child enforced.
- Cycle prevention when linking parent-child.
- If trying to marry an already married person, operation is rejected.
- Deterministic behavior; no randomness.

## How to run
1. Java 17 installed.
2. Compile:
