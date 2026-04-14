allprojects {
    group = "cn.dg32z.neko"
    version = providers.gradleProperty("nekoDatabaseVersion").orElse("1.0.0").get()
}
