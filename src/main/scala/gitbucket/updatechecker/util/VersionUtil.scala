package gitbucket.updatechecker.util

import com.github.zafarkhaja.semver.Version

import scala.util.Try

/** Lenient version handling for Git tags such as `v1.0`, `1.0.0-RC1` or `4.48.0-SNAPSHOT`. */
object VersionUtil {

  /** Strips a leading `v` and normalises separators so tags parse as semantic versions. */
  def clean(version: String): String = {
    val stripped = version.trim.stripPrefix("v").stripPrefix("V")
    stripped.replace('_', '.').takeWhile(c => c.isLetterOrDigit || c == '.' || c == '-' || c == '+')
  }

  def parse(version: String): Option[Version] = Try(Version.parse(clean(version))).toOption

  /** Orders two version strings, falling back to natural ordering for non-semver tags. */
  def compare(a: String, b: String): Int =
    (parse(a), parse(b)) match {
      case (Some(x), Some(y)) => x.compareTo(y)
      case _                  => naturalCompare(clean(a), clean(b))
    }

  def isNewer(latest: String, installed: String): Boolean = compare(latest, installed) > 0

  /** Picks the highest version from tag names. */
  def pickLatest(tags: Seq[String]): Option[String] =
    tags.filter(_.nonEmpty).sortWith((a, b) => compare(a, b) < 0).lastOption

  /** Compares strings chunk by chunk, so that `1.10` sorts after `1.9`.
    *
    * Digit runs are compared as numbers, everything else as text.
    */
  def naturalCompare(a: String, b: String): Int = {
    val chunk = """\d+|\D+""".r

    def loop(x: List[String], y: List[String]): Int =
      (x, y) match {
        case (Nil, Nil)           => 0
        case (Nil, _)             => -1
        case (_, Nil)             => 1
        case (hx :: tx, hy :: ty) =>
          val result =
            if (hx.head.isDigit && hy.head.isDigit) BigInt(hx).compare(BigInt(hy))
            else hx.compareTo(hy)
          if (result != 0) result else loop(tx, ty)
      }

    loop(chunk.findAllIn(a).toList, chunk.findAllIn(b).toList)
  }
}
