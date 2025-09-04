
package com.example.minichatgpt

import javax.net.ssl.SSLSocket
import javax.net.ssl.SSLSocketFactory

class TLSSocketFactory(private val delegate: SSLSocketFactory) : SSLSocketFactory() {
    override fun getDefaultCipherSuites() = delegate.defaultCipherSuites
    override fun getSupportedCipherSuites() = delegate.supportedCipherSuites

    override fun createSocket(s: java.net.Socket?, host: String?, port: Int, autoClose: Boolean) = patch(delegate.createSocket(s, host, port, autoClose))
    override fun createSocket(host: String?, port: Int) = patch(delegate.createSocket(host, port))
    override fun createSocket(host: String?, port: Int, localHost: java.net.InetAddress?, localPort: Int) = patch(delegate.createSocket(host, port, localHost, localPort))
    override fun createSocket(address: java.net.InetAddress?, port: Int) = patch(delegate.createSocket(address, port))
    override fun createSocket(address: java.net.InetAddress?, port: Int, local: java.net.InetAddress?, localPort: Int) = patch(delegate.createSocket(address, port, local, localPort))

    private fun patch(s: java.net.Socket): java.net.Socket {
        if (s is SSLSocket) s.enabledProtocols = arrayOf("TLSv1.2")
        return s
    }
}
