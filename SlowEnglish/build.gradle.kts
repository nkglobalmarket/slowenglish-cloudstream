// Module-level settings. The root build file comes from the forked TestPlugins repo.
version = 1

cloudstream {
    description = "Slow English podcast episodes listed by the developer"
    authors = listOf("nkglobalmarket")

    /**
    * Status int as one of the following:
    * 0: Down
    * 1: Ok
    * 2: Slow
    * 3: Beta-only
    **/
    status = 1

    tvTypes = listOf("Others")
    requiresResources = false
    language = "en"

    iconUrl = ""
}
