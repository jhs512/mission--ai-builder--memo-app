# Domain docs

This repo uses a single-context domain documentation layout.

## Layout

- `CONTEXT.md` at the repo root contains the project domain language and core concepts.
- `docs/adr/` contains architectural decision records.

## Consumer rules

- Read `CONTEXT.md` before making architectural or domain-sensitive changes.
- Read relevant ADRs in `docs/adr/` before changing architecture or reversing prior decisions.
- If `CONTEXT.md` or `docs/adr/` does not exist yet, note that the domain docs are not yet established and proceed from the codebase context.
