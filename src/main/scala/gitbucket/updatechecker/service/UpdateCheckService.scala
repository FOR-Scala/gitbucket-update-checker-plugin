package gitbucket.updatechecker.service

import gitbucket.core.GitBucketCoreModule
import gitbucket.core.plugin.PluginRegistry
import gitbucket.core.util.HttpClientUtil
import gitbucket.updatechecker.model.UpdateCheckerProfile.profile.blockingApi._
import gitbucket.updatechecker.model.{CheckSubject, MappingSource, RepoMapping, SubjectRow, UpdateResult}
import gitbucket.updatechecker.util.VersionUtil
import org.apache.http.impl.client.CloseableHttpClient

import scala.jdk.CollectionConverters._
import scala.util.control.NonFatal

/** Checks GitBucket and the installed plugins for new versions and stores the results. */
trait UpdateCheckService extends UpdateCheckerConfigService with UpdateCheckerResultService with RepoOverrideService {

  /** The version of the running GitBucket. */
  def coreVersion: String = GitBucketCoreModule.getVersions.asScala.last.getVersion

  /** The running components that can have an update. */
  def subjects: Seq[CheckSubject] =
    Seq(CheckSubject("gitbucket", "GitBucket", coreVersion, None)) ++
      PluginRegistry().getPlugins().map { plugin =>
        CheckSubject(plugin.pluginId, plugin.pluginName, plugin.pluginVersion, Some(plugin.pluginJar.getName))
      }

  /** The repository checked for a subject. */
  def mappingOf(subject: CheckSubject, overrides: Map[String, String]): Option[RepoMapping] =
    if (subject.id == "gitbucket") Some(RepoMapping("gitbucket/gitbucket", MappingSource.Builtin))
    else RepoMappings.resolve(subject.id, subject.jarName.getOrElse(""), overrides)

  private def overrideMap(implicit s: Session): Map[String, String] =
    getOverrides().map(o => o.pluginId -> o.fullName).toMap

  /** One row per running component, with its last result and current mapping. */
  def subjectRows()(implicit s: Session): Seq[SubjectRow] = {
    val results = getResults().map(r => r.subjectId -> r).toMap
    val overrides = overrideMap
    subjects.map(subject => SubjectRow(subject, results.get(subject.id), mappingOf(subject, overrides)))
  }

  /** Runs a check for every subject and replaces the stored results. */
  def runCheck()(implicit s: Session): Seq[UpdateResult] = UpdateCheckService.CheckLock.synchronized {
    val overrides = overrideMap
    val checkedAt = Some(System.currentTimeMillis())
    val checked = subjects
    val results = HttpClientUtil.withHttpClient(None) { client =>
      checked.map(subject => check(client, subject, overrides, checkedAt))
    }
    saveResults(results)
    results
  }

  private def check(
    client: CloseableHttpClient,
    subject: CheckSubject,
    overrides: Map[String, String],
    checkedAt: Option[Long]
  ): UpdateResult =
    mappingOf(subject, overrides) match {
      case None =>
        UpdateResult(subject.id, subject.installedVersion, None, None, None, checkedAt, None)
      case Some(mapping) =>
        try {
          LatestReleaseClient.latestVersion(client, mapping.owner, mapping.name) match {
            case Left(error) =>
              UpdateResult(subject.id, subject.installedVersion, None, None, None, checkedAt, Some(error))
            case Right(None) =>
              UpdateResult(
                subject.id,
                subject.installedVersion,
                None,
                None,
                None,
                checkedAt,
                Some("No releases or tags found")
              )
            case Right(Some(latest)) =>
              val checksum =
                if (subject.id == "gitbucket" && VersionUtil.isNewer(latest.tag, subject.installedVersion)) {
                  LatestReleaseClient.warSha256(client, latest.tag)
                } else None
              UpdateResult(
                subject.id,
                subject.installedVersion,
                Some(latest.tag),
                Some(latest.url(mapping.owner, mapping.name)),
                checksum,
                checkedAt,
                None
              )
          }
        } catch {
          case NonFatal(e) =>
            UpdateResult(
              subject.id,
              subject.installedVersion,
              None,
              None,
              None,
              checkedAt,
              Some(Option(e.getMessage).getOrElse(e.getClass.getSimpleName))
            )
        }
    }
}

object UpdateCheckService {

  /** Serialises the check of the scheduler and of the admin page. */
  private[service] val CheckLock = new Object
}
