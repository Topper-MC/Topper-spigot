- **Add Ignore & Reset Filter**\
  This is an expansion to Ignore & Reset Permission.\
  You can add custom filters to make the Top Holder skip updates or reset values if the player meets the filter.\
  Currently the built-in filters are Permission, OP, Banned, and PlaceholderAPI.\
  [Wiki](https://topper-mc.github.io/Wiki/topper/extra/ignore_reset_filter/)
- **Add Name Cache for servers not supporting Player Profile**
- **Make some optimizations for all tasks**\
  After a local benchmark, I noticed some gaps in the Update, Snapshot and Storage tasks, so I've made some changes.\
  Now, the plugin would probably use less CPU and have less moving parts.
- **Update the core to its latest version**\
  This also introduces a breaking change on the template this plugin uses to manage Top Holders.\
  Therefore, any plugin hooking into the plugin may need updating their code to use the updated logic.
- **Add a small guidance on how to tune the plugin**\
  [Wiki](https://topper-mc.github.io/Wiki/topper/config/#performance-guide)