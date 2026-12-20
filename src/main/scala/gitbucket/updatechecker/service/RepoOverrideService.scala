package gitbucket.updatechecker.service

import gitbucket.updatechecker.model.RepoOverride
import gitbucket.updatechecker.model.UpdateCheckerProfile._
import gitbucket.updatechecker.model.UpdateCheckerProfile.profile.blockingApi._

/** Reads and writes the administrator-defined plugin repositories. */
trait RepoOverrideService {

  def getOverrides()(implicit s: Session): Seq[RepoOverride] = RepoOverrides.sortBy(_.pluginId).list

  def saveOverride(repoOverride: RepoOverride)(implicit s: Session): Unit = {
    RepoOverrides.insertOrUpdate(repoOverride)
    ()
  }

  def deleteOverride(pluginId: String)(implicit s: Session): Unit = {
    RepoOverrides.filter(_.pluginId === pluginId).delete
    ()
  }
}
