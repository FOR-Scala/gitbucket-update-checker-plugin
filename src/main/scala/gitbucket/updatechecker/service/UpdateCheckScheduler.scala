package gitbucket.updatechecker.service

import gitbucket.core.model.Profile.profile.blockingApi._
import gitbucket.core.servlet.Database
import gitbucket.updatechecker.model.UpdateCheckerSetting
import org.slf4j.LoggerFactory

import java.util.concurrent.atomic.AtomicBoolean

/** Runs the update check periodically in a daemon thread. */
object UpdateCheckScheduler
    extends UpdateCheckService
    with UpdateCheckerConfigService
    with UpdateCheckerResultService
    with RepoOverrideService {

  private val logger = LoggerFactory.getLogger(getClass)

  /** Lets GitBucket finish its startup transaction before the first check. */
  private val InitialDelayMillis = 30 * 1000L

  /** Granularity of the sleep, so that a stop is noticed quickly. */
  private val TickMillis = 60 * 1000L

  private val stopped = new AtomicBoolean(false)

  @volatile private var thread: Option[Thread] = None

  /** Starts the background thread, if it is not running yet. */
  def start(): Unit = synchronized {
    if (thread.isEmpty) {
      stopped.set(false)
      val t = new Thread(() => loop(), "gitbucket-update-checker")
      t.setDaemon(true)
      t.start()
      thread = Some(t)
    }
  }

  /** Stops the background thread. */
  def stop(): Unit = synchronized {
    stopped.set(true)
    thread.foreach(_.interrupt())
    thread = None
  }

  private def loop(): Unit = {
    sleep(InitialDelayMillis)
    while (!stopped.get) {
      val hours =
        try {
          Database() withTransaction { implicit session =>
            val interval = intervalHours()
            runCheck()
            interval
          }
        } catch {
          case _: InterruptedException =>
            return
          case e: Exception =>
            logger.warn("Update check failed", e)
            UpdateCheckerSetting.DefaultIntervalHours
        }
      sleep(hours.toLong * 60L * 60L * 1000L)
    }
  }

  private def sleep(millis: Long): Unit = {
    val until = System.currentTimeMillis() + millis
    while (!stopped.get && System.currentTimeMillis() < until) {
      try Thread.sleep(math.min(TickMillis, math.max(1L, until - System.currentTimeMillis())))
      catch {
        case _: InterruptedException => return
      }
    }
  }
}
