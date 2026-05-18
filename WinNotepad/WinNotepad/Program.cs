using Microsoft.Windows.ApplicationModel.DynamicDependency;

[global::System.STAThread]
public static class Program
{
    static void Main(string[] args)
    {
        // Windows App SDK 1.5 bootstrapper for unpackaged apps
        Bootstrap.Initialize(0x00010005);

        WinRT.ComWrappersSupport.InitializeComWrappers();
        global::Microsoft.UI.Xaml.Application.Start((p) =>
        {
            var context = new global::Microsoft.UI.Dispatching.DispatcherQueueSynchronizationContext(
                global::Microsoft.UI.Dispatching.DispatcherQueue.GetForCurrentThread());
            global::System.Threading.SynchronizationContext.SetSynchronizationContext(context);
            new WinNotepad.App();
        });

        Bootstrap.Shutdown();
    }
}
