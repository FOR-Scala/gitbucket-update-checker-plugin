package gitbucket.updatechecker.model

import gitbucket.updatechecker.util.VersionUtil

/** The state of one subject, derived from the stored result and the running version. */
sealed abstract class CheckStatus(val label: String, val cssClass: String)

object CheckStatus {
  case object NeverChecked extends CheckStatus("Not checked yet", "muted")
  case object SourceUnknown extends CheckStatus("Source unknown", "muted")
  case object UpToDate extends CheckStatus("Up to date", "text-success")
  case class UpdateAvailable(latest: String) extends CheckStatus(s"Update available: $latest", "text-warning")
  case class Failed(message: String) extends CheckStatus(s"Error: $message", "text-danger")

  /** Derives the status of a subject from its last stored result. */
  def of(result: Option[UpdateResult], installedVersion: String): CheckStatus =
    result match {
      case None                         => NeverChecked
      case Some(r) if r.error.isDefined => Failed(r.error.get)
      case Some(r)                      =>
        r.latestVersion match {
          case Some(latest) if VersionUtil.isNewer(latest, installedVersion) =>
            UpdateAvailable(VersionUtil.clean(latest))
          case Some(_) => UpToDate
          case None    => SourceUnknown
        }
    }
}
