package gitbucket.updatechecker.model

/** Something whose version is checked: GitBucket itself or an installed plugin.
  *
  * @param id
  *   `gitbucket` for the core, the plugin id otherwise
  * @param name
  *   the display name
  * @param installedVersion
  *   the version that is currently running
  * @param jarName
  *   the file name of the plugin jar, used to guess the repository
  */
case class CheckSubject(id: String, name: String, installedVersion: String, jarName: Option[String])
