// Parallel modules would otherwise reuse Karma's default port. After one server stops, its browser
// can reconnect to the next server on that port and run that module's tests again.
config.set({ port: 0 }); // The operating system assigns a free port.
