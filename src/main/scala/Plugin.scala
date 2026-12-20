import gitbucket.core.controller.Context
import gitbucket.core.plugin.{Link, PluginRegistry}
import gitbucket.core.service.SystemSettingsService.SystemSettings
import gitbucket.updatechecker.controller.UpdateCheckerController
import gitbucket.updatechecker.service.UpdateCheckScheduler
import io.github.gitbucket.solidbase.migration.LiquibaseMigration
import io.github.gitbucket.solidbase.model.Version

import javax.servlet.ServletContext

class Plugin extends gitbucket.core.plugin.Plugin {

  override val pluginId: String = "update-checker"

  override val pluginName: String = "Update Checker Plugin"

  override val description: String =
    "Checks GitBucket and the installed plugins against their latest GitHub releases."

  override val versions: List[Version] = List(
    new Version("0.1.0", new LiquibaseMigration("update/gitbucket-update-checker_0.1.xml"))
  )

  override val controllers: Seq[(String, UpdateCheckerController)] = Seq("/*" -> new UpdateCheckerController())

  override val systemSettingMenus: Seq[(Context) => Option[Link]] =
    Seq((_: Context) => Some(Link("updates", "Updates", "admin/updates", Some("sync"))))

  override def initialize(
    registry: PluginRegistry,
    context: ServletContext,
    settings: SystemSettings
  ): Unit = {
    super.initialize(registry, context, settings)
    UpdateCheckScheduler.start()
  }

  override def shutdown(
    registry: PluginRegistry,
    context: ServletContext,
    settings: SystemSettings
  ): Unit = {
    UpdateCheckScheduler.stop()
    super.shutdown(registry, context, settings)
  }
}
