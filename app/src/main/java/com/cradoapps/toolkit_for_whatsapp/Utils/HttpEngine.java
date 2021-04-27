/*
 * Copyright (c) Crado Inc. and its affiliates.
 * All rights reserved.
 * For more info, visit www.cradoapps.com
 */

package com.cradoapps.toolkit_for_whatsapp.Utils;


import java.io.IOException;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class HttpEngine {




    public HttpEngine( ) {

    }

    public Response executeGetRequest(String route) throws IOException {

        System.out.println("executeGetRequest called URL: "+route);



        OkHttpClient client = new OkHttpClient().newBuilder()
                .build();
        Request request = new Request.Builder()
                .url(route)
                .method("GET", null)
                .build();
        Response response = null;
        try {
            response = client.newCall(request).execute();

        } catch (IOException e) {
            e.printStackTrace();
            return  null;
        }
//        System.out.println("RESPONSE: "+response.body().string());

        return response;
    }


    public Response executePutRequest(String route,String requestPayload) throws IOException {

        MediaType JSON = MediaType.parse("text/plain; charset=utf-8");
        RequestBody requestBody = RequestBody.create(JSON, requestPayload);

        OkHttpClient client = new OkHttpClient().newBuilder()
                .build();
       // MediaType mediaType = MediaType.parse("text/plain");
        Request request = new Request.Builder()
                .url(route)
                .method("PUT", requestBody)
                .addHeader("Content-Type", "text/plain")
                .build();

        Response response = null;
        try {
            response = client.newCall(request).execute();

        } catch (IOException e) {
            e.printStackTrace();
            return  null;
        }

        return response;
    }

    public Response executePostRequest(String route,String requestPayload) throws IOException {

        MediaType JSON = MediaType.parse("application/json; charset=utf-8");
        RequestBody requestBody = RequestBody.create(JSON, requestPayload);

        OkHttpClient client = new OkHttpClient().newBuilder()
                .build();
        // MediaType mediaType = MediaType.parse("text/plain");
        Request request = new Request.Builder()
                .url(route)
                .method("POST", requestBody)
                .addHeader("Content-Type", "application/json")
                .build();

        Response response = null;
        try {
            response = client.newCall(request).execute();

        } catch (IOException e) {
            e.printStackTrace();
            return  null;
        }

        return response;
    }





}
