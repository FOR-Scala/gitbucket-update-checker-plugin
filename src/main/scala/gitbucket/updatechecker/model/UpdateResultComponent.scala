package gitbucket.updatechecker.model

import gitbucket.core.model.Profile

/** The `UPDATE_CHECKER_RESULT` table, defined like the GitBucket core tables. */
trait UpdateResultComponent { self: Profile =>
  import profile.api._

  lazy val UpdateResults = TableQuery[UpdateResults]

  class UpdateResults(tag: Tag) extends Table[UpdateResult](tag, "UPDATE_CHECKER_RESULT") {
    val subjectId = column[String]("SUBJECT_ID", O.PrimaryKey)
    val installedVersion = column[String]("INSTALLED_VERSION")
    val latestVersion = column[Option[String]]("LATEST_VERSION")
    val releaseUrl = column[Option[String]]("RELEASE_URL")
    val checksumSha256 = column[Option[String]]("CHECKSUM_SHA256")
    val checkedAt = column[Option[Long]]("CHECKED_AT")
    val error = column[Option[String]]("ERROR_MESSAGE")

    def * = (subjectId, installedVersion, latestVersion, releaseUrl, checksumSha256, checkedAt, error)
      .<>((UpdateResult.apply _).tupled, UpdateResult.unapply)
  }
}
