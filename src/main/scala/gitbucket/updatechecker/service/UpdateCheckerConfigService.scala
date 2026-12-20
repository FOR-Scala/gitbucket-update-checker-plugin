package gitbucket.updatechecker.service

import gitbucket.updatechecker.model.UpdateCheckerProfile._
import gitbucket.updatechecker.model.UpdateCheckerProfile.profile.blockingApi._
import gitbucket.updatechecker.model.UpdateCheckerSetting

/** Reads and writes the plugin configuration. */
trait UpdateCheckerConfigService {

  def intervalHours()(implicit s: Session): Int = {
    val stored = UpdateCheckerSettings.filter(_.name === UpdateCheckerSetting.IntervalHours).firstOption
    UpdateCheckerSetting.clampInterval(stored.flatMap(x => scala.util.Try(x.value.toInt).toOption))
  }

  def saveIntervalHours(hours: Int)(implicit s: Session): Unit = {
    val clamped = UpdateCheckerSetting.clampInterval(Some(hours))
    UpdateCheckerSettings.insertOrUpdate(UpdateCheckerSetting(UpdateCheckerSetting.IntervalHours, clamped.toString))
    ()
  }
}
