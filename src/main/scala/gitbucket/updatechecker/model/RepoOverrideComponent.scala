package gitbucket.updatechecker.model

import gitbucket.core.model.Profile

/** The `UPDATE_CHECKER_REPO_OVERRIDE` table, defined like the GitBucket core tables. */
trait RepoOverrideComponent { self: Profile =>
  import profile.api._

  lazy val RepoOverrides = TableQuery[RepoOverrides]

  class RepoOverrides(tag: Tag) extends Table[RepoOverride](tag, "UPDATE_CHECKER_REPO_OVERRIDE") {
    val pluginId = column[String]("PLUGIN_ID", O.PrimaryKey)
    val owner = column[String]("OWNER_NAME")
    val repository = column[String]("REPOSITORY_NAME")

    def * = (pluginId, owner, repository).<>((RepoOverride.apply _).tupled, RepoOverride.unapply)
  }
}
