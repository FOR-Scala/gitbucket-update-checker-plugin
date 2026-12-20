package gitbucket.updatechecker.model

/** An administrator-defined source repository for a plugin, taking precedence over the bundled list.
  *
  * @param pluginId
  *   the id of the plugin
  * @param owner
  *   the owner of the GitHub repository
  * @param repository
  *   the name of the GitHub repository
  */
case class RepoOverride(pluginId: String, owner: String, repository: String) {

  /** The repository in `owner/name` form. */
  def fullName: String = s"$owner/$repository"
}
