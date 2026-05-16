
data class FileItem private constructor(
    var id: String = "",
    val name: String = "",
    val mimeType: String = "",
    val storagePath: String = "",
    val downloadUrl: String = "",
    val sizeBytes: Long = 0L,
    val createdAt: Long = 0L
) {

    constructor() : this("", "", "", "", "", 0L, 0L)

    class Builder(
        var name: String = "",
        var mimeType: String = "",
        var storagePath: String = "",
        var downloadUrl: String = "",
        var sizeBytes: Long = 0L,
        var createdAt: Long = System.currentTimeMillis()
    ) {

        fun name(name: String) = apply { this.name = name }

        fun mimeType(mimeType: String) = apply { this.mimeType = mimeType }

        fun storagePath(storagePath: String) = apply { this.storagePath = storagePath }

        fun downloadUrl(downloadUrl: String) = apply { this.downloadUrl = downloadUrl }

        fun sizeBytes(sizeBytes: Long) = apply { this.sizeBytes = sizeBytes }

        fun createdAt(createdAt: Long) = apply { this.createdAt = createdAt }

        fun build() = FileItem(
            "",
            name,
            mimeType,
            storagePath,
            downloadUrl,
            sizeBytes,
            createdAt
        )
    }
}