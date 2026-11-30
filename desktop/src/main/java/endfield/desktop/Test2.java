package endfield.desktop;

import arc.util.Log;
import jdk.internal.reflect.Reflection;
import org.jetbrains.annotations.TestOnly;

import java.lang.reflect.Modifier;
import java.util.HashSet;
import java.util.Set;
import java.util.StringJoiner;

import static endfield.desktop.Demodulator.openModule;

@TestOnly
public class Test2 {
	public static Set<String> getPackages(Class<?> clazz) {
		return clazz.getModule().getPackages();
	}

	public static Set<Module> getJvmModules() {
		return ModuleLayer.boot().modules();
	}

	public static Set<String> getJvmPackages() {
		HashSet<String> packages = new HashSet<>();

		for (Module module : ModuleLayer.boot().modules()) {
			packages.addAll(module.getPackages());
		}

		return packages;
	}

	public static void openAll() {
		try {
			Module em = Test2.class.getModule();

			for (Module module : ModuleLayer.boot().modules()) {
				for (String pkg : module.getPackages()) {
					openModule(module, pkg, em);
				}
			}
		} catch (Throwable e) {
			Log.err(e);
		}
	}

	public static int getClassFlags(Class<?> c) {
		if (c == null) throw new NullPointerException("c is null");

		return Reflection.getClassAccessFlags(c);
	}

	public static String getClassFlagsToString(Class<?> c) {
		int mod = getClassFlags(c);

		StringJoiner sj = new StringJoiner(" ");

		if ((mod & Modifier.PUBLIC) != 0) sj.add("public");

		if ((mod & 0x00000020) != 0) sj.add("super");

		if ((mod & Modifier.ABSTRACT) != 0) sj.add("abstract");
		if ((mod & Modifier.STATIC) != 0) sj.add("static");
		if ((mod & Modifier.FINAL) != 0) sj.add("final");
		if ((mod & Modifier.STRICT) != 0) sj.add("strictfp");
		if ((mod & Modifier.INTERFACE) != 0) sj.add("interface");

		if ((mod & 0x00001000) != 0) sj.add("synthetic");
		if ((mod & 0x00002000) != 0) sj.add("annotation");
		if ((mod & 0x00004000) != 0) sj.add("enum");
		if ((mod & 0x00008000) != 0) sj.add("module");

		return sj.toString();
	}
}
