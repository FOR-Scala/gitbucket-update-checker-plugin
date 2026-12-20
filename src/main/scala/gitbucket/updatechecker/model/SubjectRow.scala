package gitbucket.updatechecker.model

/** One row of the admin page: a subject, its last result and the repository it is checked against. */
case class SubjectRow(
  subject: CheckSubject,
  result: Option[UpdateResult],
  mapping: Option[RepoMapping],
  status: CheckStatus
) {

  /** The latest version found, if any. */
  def latest: Option[String] = result.flatMap(_.latestVersion)

  /** Whether a newer version than the installed one is available. */
  def hasUpdate: Boolean =
    status match {
      case CheckStatus.UpdateAvailable(_) => true
      case _                              => false
    }
}

object SubjectRow {

  def apply(subject: CheckSubject, result: Option[UpdateResult], mapping: Option[RepoMapping]): SubjectRow =
    new SubjectRow(subject, result, mapping, CheckStatus.of(result, subject.installedVersion))
}
