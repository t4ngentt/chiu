# Design review — 1.0.2 pass

Reviewed against `docs/DESIGN_AGENT_BRIEF.md` and `docs/DESIGN.md`. Scope: live grouping,
progressive transaction entry, visible selection, filter clearing, Home first-bill, and the
large-text widget. This was a state/feedback review, not a restyle.

## Resolved before shipping

| Priority | Finding | Resolution |
|---|---|---|
| High | Filtered/search-empty Transactions showed “No transactions yet / Add your first expense”, contradicting the active filters. | Added a distinct `NoMatches` state with “No matching transactions” and a single “Clear search & filters” action. |
| High | Selection rows still announced “Edit transaction”, and the checkbox had no merchant label. | Conditional Select/Deselect click labels and a checkbox content description from the row title. |
| High | Bulk categorize listed income and expense categories together and could assign a mismatched kind. | UI filters by the selected rows’ kind and disables the action for mixed selections; the ViewModel validates category kind before writing. |
| High | New category dialog closed before the category was persisted; a quick Save could keep the old/null category. | `isCreatingCategory` disables Save while the category is written; success selects it, failure shows the existing error path. |
| High | Widget could clip at advertised sizes and shrank type below the 12sp floor at large text. | Uses Glance `LocalSize` plus font scale for a compact layout, keeps 14/12sp, allows two lines, raises minimum height to 60dp. |
| Medium | Save haptic fired on tap, not on success. | Haptic moved to `AddTransactionHost`’s `saved` collector. |
| Medium | “N filters active” chip actually cleared filters. | Relabelled to “Clear N filters” with a close affordance. |
| Medium | Home first-bill prompt was unanchored and claimed salary affects safe-to-spend. | Added a Recurring bills section heading and removed the salary claim. |
| Medium | Progressive disclosure could hide a note/favourite that would still save. | Auto-expand watches note/favourite; collapsed control shows “More details · added” and an expanded/collapsed state description. |
| Medium | Select icon state was split between local mode and surviving IDs. | One `selecting = selectionMode || selectedIds.isNotEmpty()` drives icon, tint, and list; icon swaps to Check. |
| Low | New-category dialog lacked focus/context/cap/saveable state. | Focus request (unless TalkBack), expense/income subtitle, 40-char cap, `rememberSaveable`. |
| Low | New category could sink below a long chip grid. | New category is now the first chip in the row. |

## Still intentionally deferred

- Full screenshot/Roborazzi matrix and device TalkBack/large-text verification.
- An explicit undo for bulk categorize; the current path is validated but has no undo.
- Real paging/SQL aggregates and lazy per-destination ViewModels (scale work, not a visual
  issue).
- A full motion pass on the add-sheet detail expansion; the current state change is instant.
