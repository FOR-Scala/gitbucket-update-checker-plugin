package gitbucket.updatechecker.service

import gitbucket.updatechecker.util.VersionUtil
import org.apache.http.client.config.RequestConfig
import org.apache.http.client.methods.HttpGet
import org.apache.http.impl.client.CloseableHttpClient
import org.apache.http.util.EntityUtils

import scala.util.Try

/** Finds the latest release tag of a GitHub repository.
  *
  * The GitHub web redirect (`/releases/latest` to `/releases/tag/<tag>`) is used instead of the API: it has no rate
  * limit and no authentication requirement. Repositories without releases fall back to the highest tag, read with JGit.
  */
object LatestReleaseClient {

  private val MaxRedirects = 5
  private val TagMarker = "/releases/tag/"

  /** A version found in a repository.
    *
    * @param tag
    *   the tag name as published
    * @param release
    *   whether it comes from a release (otherwise from a plain tag)
    */
  case class LatestVersion(tag: String, release: Boolean) {

    def url(owner: String, repository: String): String =
      if (release) s"https://github.com/$owner/$repository/releases/tag/$tag"
      else s"https://github.com/$owner/$repository/tree/$tag"
  }

  /** Extracts the tag from a GitHub release URL (`.../releases/tag/v1.0`). */
  def tagFromLocation(location: String): Option[String] = {
    val index = location.indexOf(TagMarker)
    if (index < 0) None
    else
      Option(location.substring(index + TagMarker.length).takeWhile(c => c != '?' && c != '#').stripSuffix("/"))
        .filter(_.nonEmpty)
  }

  /** Follows `github.com/<owner>/<repo>/releases/latest` to its release tag. */
  def latestTag(client: CloseableHttpClient, owner: String, repository: String): Either[String, Option[String]] = {

    def fetch(url: String, hops: Int): Either[String, Option[String]] =
      if (hops > MaxRedirects) Left("too many redirects")
      else {
        val get = new HttpGet(url)
        get.setConfig(RequestConfig.custom().setRedirectsEnabled(false).build())
        val response = client.execute(get)
        try {
          val status = response.getStatusLine.getStatusCode
          val location = Option(response.getFirstHeader("Location")).map(_.getValue)
          if (status >= 300 && status < 400) {
            location match {
              case Some(l) if tagFromLocation(l).isDefined => Right(tagFromLocation(l))
              case Some(l)                                 => fetch(resolve(url, l), hops + 1)
              case None                                    => Left(s"HTTP $status without Location")
            }
          } else if (status == 200 || status == 404) Right(None)
          else Left(s"HTTP $status")
        } finally response.close()
      }

    fetch(s"https://github.com/$owner/$repository/releases/latest", 0)
  }

  private def resolve(base: String, location: String): String =
    Try(new java.net.URI(base).resolve(location).toString).getOrElse(location)

  /** Reads the tags of a repository with JGit, for repositories without releases. */
  def remoteTags(owner: String, repository: String): Either[String, Seq[String]] =
    try {
      import org.eclipse.jgit.api.Git
      import scala.jdk.CollectionConverters._
      val tags = Git
        .lsRemoteRepository()
        .setRemote(s"https://github.com/$owner/$repository.git")
        .setTags(true)
        .setHeads(false)
        .call()
        .asScala
        .map(_.getName.stripPrefix("refs/tags/"))
        .filterNot(_.endsWith("^{}"))
        .toSeq
      Right(tags)
    } catch {
      case e: Exception => Left(Option(e.getMessage).getOrElse(e.getClass.getSimpleName))
    }

  /** The latest release or, when there is no release, the highest tag. */
  def latestVersion(
    client: CloseableHttpClient,
    owner: String,
    repository: String
  ): Either[String, Option[LatestVersion]] =
    latestTag(client, owner, repository).flatMap {
      case Some(tag) => Right(Some(LatestVersion(tag, release = true)))
      case None => remoteTags(owner, repository).map(tags => VersionUtil.pickLatest(tags).map(LatestVersion(_, false)))
    }

  /** Reads the sha256 of the GitBucket war attached to a release, if it is published. */
  def warSha256(client: CloseableHttpClient, tag: String): Option[String] =
    try {
      val get = new HttpGet(s"https://github.com/gitbucket/gitbucket/releases/download/$tag/gitbucket.war.sha256")
      val response = client.execute(get)
      try {
        if (response.getStatusLine.getStatusCode != 200 || response.getEntity == null) None
        else
          EntityUtils
            .toString(response.getEntity, "UTF-8")
            .split("\\s+")
            .find(token => token.matches("[0-9a-fA-F]{64}"))
            .map(_.toLowerCase)
      } finally response.close()
    } catch {
      case _: Exception => None
    }
}
