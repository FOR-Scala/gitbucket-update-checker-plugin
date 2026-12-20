package gitbucket.updatechecker.service

import gitbucket.updatechecker.model.UpdateCheckerProfile._
import gitbucket.updatechecker.model.UpdateCheckerProfile.profile.blockingApi._
import gitbucket.updatechecker.model.UpdateResult

/** Reads and writes the results of the last update check. */
trait UpdateCheckerResultService {

  def getResults()(implicit s: Session): Seq[UpdateResult] = UpdateResults.sortBy(_.subjectId).list

  /** Replaces the stored results with the outcome of a check. */
  def saveResults(results: Seq[UpdateResult])(implicit s: Session): Unit = {
    UpdateResults.delete
    results.foreach(result => UpdateResults.insertOrUpdate(result))
    ()
  }
}
