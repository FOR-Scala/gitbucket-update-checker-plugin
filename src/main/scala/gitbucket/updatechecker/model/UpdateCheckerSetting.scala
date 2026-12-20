package gitbucket.updatechecker.model

/** A configuration entry of the plugin.
  *
  * @param name
  *   the key, see [[UpdateCheckerSetting]]
  * @param value
  *   the stored value
  */
case class UpdateCheckerSetting(name: String, value: String)

object UpdateCheckerSetting {

  /** Key of the interval between two checks, in hours. */
  val IntervalHours = "interval_hours"

  /** One week: GitBucket and its plugins do not release that often. */
  val DefaultIntervalHours = 168

  /** One day: never check more often than that, even if configured to. */
  val MinIntervalHours = 24

  /** Clamps a configured interval to the supported range. */
  def clampInterval(hours: Option[Int]): Int =
    hours.filter(_ > 0).map(h => math.max(MinIntervalHours, h)).getOrElse(DefaultIntervalHours)
}
