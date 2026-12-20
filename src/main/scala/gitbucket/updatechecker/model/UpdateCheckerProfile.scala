package gitbucket.updatechecker.model

import gitbucket.core.model.CoreProfile

/** The Slick profile of the plugin: the core tables plus the plugin's own tables. */
object UpdateCheckerProfile
    extends CoreProfile
    with UpdateResultComponent
    with UpdateCheckerSettingComponent
    with RepoOverrideComponent
