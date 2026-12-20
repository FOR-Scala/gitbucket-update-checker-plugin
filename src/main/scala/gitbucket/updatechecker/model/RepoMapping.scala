package gitbucket.updatechecker.model

/** Where the mapping from a plugin to its source repository comes from. */
sealed abstract class MappingSource(val label: String)

object MappingSource {
  case object Builtin extends MappingSource("built-in")
  case object Override extends MappingSource("admin override")
  case object Bundled extends MappingSource("bundled list")
  case object Heuristic extends MappingSource("jar name")
}

/** The GitHub repository checked for a subject.
  *
  * @param repository
  *   the repository in `owner/name` form
  * @param source
  *   where the mapping comes from
  */
case class RepoMapping(repository: String, source: MappingSource) {

  def owner: String = repository.takeWhile(_ != '/')

  def name: String = repository.split('/').lift(1).getOrElse("")
}
