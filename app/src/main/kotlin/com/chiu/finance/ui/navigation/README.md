# ui/navigation

The floating pill dock.

- Four destinations: Home, Transactions, Budgets, Calendar, plus quick-add.
- The active destination expands into an icon + label pill; inactive items keep content
  descriptions.
- Navigation switches tabs by replacing the top-level back-stack entry, so the dock never
  grows an unbounded history.
- The quick-add sheet is hosted at the navigation root, so it works from every destination.
