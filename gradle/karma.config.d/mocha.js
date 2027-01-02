// Match the Node timeout in faker-multiplatform-conventions. Full dictionary roundtrips are slow on busy CI hosts.
config.client.mocha = { ...config.client.mocha, timeout: 10000 };
