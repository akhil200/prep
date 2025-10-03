Drop box S3/GCS.

Uplaod,Store and download large file of different types.
Show progress indicator to the user.
List and delete objects
Share
Maintain sync across devices
Available,Scalable,Consistency.

Edge cases = Retries in case of failures.

Entities 
File - Type,size, name,content type, username ,timestamp.

CLient,LB,Server,Service,Storage.
Services - 
Donwload,Upload,Status,Sharing via presigned URL,Sync Service.


Store?? SQL for file metadata and User device related data and DocumentDB for actual contents.
Handle wide variety of filetypes?

Upload - chunk into contents at client side and then call multipart upload api.
Handle large files by chunking based on key/size and then processing those components in parallel.Comparing the checksums at both the places.

What happens if upload for 50 GB file failed after uploading 49 GB.
since we are uploading in chunks, we will have the info till which point is the data trasnferred. we will resume the upload from that point onwards.Uplaod data via chunks in queue.

Download - Client sends a request to server which validates the request from File metadata DB and then responds with a presignedURL(permission based with expiry time so that users can acces the data) to client which is used by client to get the actual contents of the file. after the download completion , client sends confirmation to the client that it is successful.
in case of failure message received server will initiate the download flow once again.
what happens if donwload fails? - retry.

Auto scaling worker pools - AWS agent can handle 400GBps lets say 30% effective due to network bandwidth etc. 120GBPS. - for 500 TB file, it will be 57 minutes for file to upload download.


Use Techniques like Compression - lossy/lossless to increase the speed.



Status service 
Track status of the process in Cache - in memory redis for fast in progress uploads/downloads - User can see the progress via Websocket(bi-directional, connection management),server sent events(lightwieght as compared to websockets) or polling(network resources are consumed badly).


Share service - based on presigned URLs

Sync Service
 Detect the case.

 Fault tolerance addressed.
 Scalabilty done.
 Consistency done - compate hash chunks.

Decrease latency??
Compression 
connection pooling
upload chunks in parallel.


Google Photos
Upload/download/view/share photos.
Organize and backup.
Search.

Scalable,low latency.
Thumbnails.
