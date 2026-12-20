package gitbucket.updatechecker.model

import gitbucket.core.model.Profile

/** The `UPDATE_CHECKER_SETTING` table, defined like the GitBucket core tables. */
trait UpdateCheckerSettingComponent { self: Profile =>
  import profile.api._

  lazy val UpdateCheckerSettings = TableQuery[UpdateCheckerSettings]

  class UpdateCheckerSettings(tag: Tag) extends Table[UpdateCheckerSetting](tag, "UPDATE_CHECKER_SETTING") {
    val name = column[String]("NAME", O.PrimaryKey)
    val value = column[String]("SETTING_VALUE")

    def * = (name, value).<>((UpdateCheckerSetting.apply _).tupled, UpdateCheckerSetting.unapply)
  }
}
