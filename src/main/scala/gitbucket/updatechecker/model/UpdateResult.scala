package gitbucket.updatechecker.model

/** Outcome of the last update check for one subject (GitBucket itself or an installed plugin).
  *
  * @param subjectId
  *   `gitbucket` for the core, the plugin id otherwise
  * @param installedVersion
  *   the version that is currently running
  * @param latestVersion
  *   the latest release tag found in the source repository, if any
  * @param releaseUrl
  *   the page of the latest release or tag, if any
  * @param checksumSha256
  *   the sha256 of the GitBucket war of the latest release, when known
  * @param checkedAt
  *   when the check ran, in epoch milliseconds
  * @param error
  *   the last warning or error, if any
  */
case class UpdateResult(
  subjectId: String,
  installedVersion: String,
  latestVersion: Option[String],
  releaseUrl: Option[String],
  checksumSha256: Option[String],
  checkedAt: Option[Long],
  error: Option[String]
)
