// Match the core Node timeout for the full dictionary roundtrip on busy CI hosts.
config.client.mocha = { ...config.client.mocha, timeout: 10000 };
