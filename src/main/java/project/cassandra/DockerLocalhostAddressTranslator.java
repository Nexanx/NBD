package project.cassandra;

import com.datastax.oss.driver.api.core.addresstranslation.AddressTranslator;
import com.datastax.oss.driver.api.core.context.DriverContext;

import java.net.InetSocketAddress;

public class DockerLocalhostAddressTranslator implements AddressTranslator {

    public DockerLocalhostAddressTranslator(DriverContext context) {
    }

    @Override
    public InetSocketAddress translate(InetSocketAddress address) {
        if (address == null) return null;

        String host = (address.getAddress() != null)
                ? address.getAddress().getHostAddress()
                : address.getHostString();

        if ("172.24.0.2".equals(host)) {
            return new InetSocketAddress("127.0.0.1", 9042);
        }
        if ("172.24.0.3".equals(host)) {
            return new InetSocketAddress("127.0.0.1", 9043);
        }

        return address;
    }

    @Override
    public void close() {
    }
}
