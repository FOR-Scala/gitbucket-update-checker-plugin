package gitbucket.updatechecker.controller

import gitbucket.core.controller.ControllerBase
import gitbucket.core.util.AdminAuthenticator
import gitbucket.core.util.Implicits._
import gitbucket.updatechecker.model.RepoOverride
import gitbucket.updatechecker.service._
import gitbucket.updatechecker.util.VersionUtil

trait UpdateCheckerControllerBase extends ControllerBase {
  self: AdminAuthenticator
    with UpdateCheckService
    with UpdateCheckerConfigService
    with UpdateCheckerResultService
    with RepoOverrideService =>

  private val RepositoryPattern = "[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+"

  get("/admin/updates")(adminOnly {
    gitbucket.updatechecker.html.updates(
      subjectRows(),
      getOverrides(),
      intervalHours(),
      flash.get("info").map(_.toString),
      flash.get("error").map(_.toString),
      RestartInstructions.forOs(System.getProperty("os.name", ""))
    )
  })

  post("/admin/updates/_check")(adminOnly {
    val results = runCheck()
    val updates = results.count(r => r.latestVersion.exists(l => VersionUtil.isNewer(l, r.installedVersion)))
    flash.update("info", s"Checked ${results.size} components, $updates update(s) available.")
    redirect("/admin/updates")
  })

  post("/admin/updates/settings")(adminOnly {
    params.get("intervalDays").flatMap(v => scala.util.Try(v.trim.toInt).toOption) match {
      case Some(days) if days >= 1 =>
        saveIntervalHours(days * 24)
        flash.update("info", "Settings saved.")
      case _ =>
        flash.update("error", "The check interval must be at least 1 day.")
    }
    redirect("/admin/updates")
  })

  post("/admin/updates/mappings")(adminOnly {
    val pluginId = params.getOrElse("pluginId", "").trim
    val repository = params.getOrElse("repository", "").trim
    if (pluginId.isEmpty) {
      flash.update("error", "The plugin id must not be empty.")
    } else if (!repository.matches(RepositoryPattern)) {
      flash.update("error", "The repository must be in owner/name form.")
    } else {
      val parts = repository.split("/", 2)
      saveOverride(RepoOverride(pluginId, parts(0), parts(1)))
      flash.update("info", s"Mapping for $pluginId saved.")
    }
    redirect("/admin/updates")
  })

  post("/admin/updates/mappings/_delete")(adminOnly {
    params.get("pluginId").map(_.trim).filter(_.nonEmpty).foreach { pluginId =>
      deleteOverride(pluginId)
      flash.update("info", s"Mapping for $pluginId deleted.")
    }
    redirect("/admin/updates")
  })
}

class UpdateCheckerController
    extends UpdateCheckerControllerBase
    with AdminAuthenticator
    with UpdateCheckService
    with UpdateCheckerConfigService
    with UpdateCheckerResultService
    with RepoOverrideService
