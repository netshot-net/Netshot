/**
 * Copyright 2013-present Netshot
 * 
 * This file is part of Netshot project.
 * 
 * Netshot is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 * 
 * Netshot is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with Netshot.  If not, see <http://www.gnu.org/licenses/>.
 */
package net.netshot.netshot;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.fields;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.methods;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.Dependency;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaConstructorCall;
import com.tngtech.archunit.core.domain.JavaField;
import com.tngtech.archunit.core.domain.JavaMethod;
import com.tngtech.archunit.core.domain.JavaMethodCall;
import com.tngtech.archunit.core.domain.JavaModifier;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;

import net.netshot.netshot.testing.UnitTest;

/**
 * Architecture rules encoding the TARGET layering (see the layering refactor plan).
 *
 * <p>All the rules are strict. A rule with violations which can't be removed at once can be frozen with
 * FreezingArchRule: the violations existing when the store was generated are recorded in
 * src/test/resources/archunit_store and tolerated; only NEW violations fail the build.</p>
 *
 * <p>Regenerating the store after a planned package move (violation descriptions contain class names, so a
 * rename makes old entries stale and the moved ones "new"): delete src/test/resources/archunit_store and run
 * "./mvnw test -Dtest=ArchitectureTest" once (the store is recreated since allowStoreCreation=true), then
 * review the diff of the store: it must only shrink or follow renames. Alternatively refreeze existing rules
 * (rewrites the stored violations of rules that already have a store file) with
 * "./mvnw test -Dtest=ArchitectureTest -DargLine=-Darchunit.freeze.refreeze=true".</p>
 */
@UnitTest
@AnalyzeClasses(packages = "net.netshot.netshot", importOptions = ImportOption.DoNotIncludeTests.class)
final class ArchitectureTest {

	private static final String ROOT = "net.netshot.netshot.";

	/** The package of the features, under the root: each feature is a package of its own, {@code feature.<name>}. */
	private static final String FEATURE_PACKAGE = "feature";

	/**
	 * The layers of the feature packages ({@code feature.<name>}), from the bottom: a package may depend on the packages
	 * of the layers below its own, not on the other packages of its layer (see the backend architecture page).
	 */
	private static final List<List<String>> FEATURE_LAYERS = List.of(
		List.of("domain", "vault"),
		List.of("credentials"),
		List.of("driver"),
		List.of("inventory"),
		List.of("access"),
		List.of("diagnostic"),
		List.of("devicescript"),
		List.of("compliance", "userscript"),
		List.of("task"),
		List.of("report", "cluster"));

	/**
	 * The feature packages out of the layers, which depend on platform only (and on each other as listed), with the
	 * feature packages which may use them (the API channels and the composition root use them all).
	 */
	private static final Map<String, Set<String>> SIDE_PACKAGE_USERS = Map.of(
		"aaa", Set.of("cluster", "system"),
		"hook", Set.of(),
		"system", Set.of());

	/** The top-level packages out of the features: the building blocks, the API channels, the composition root, the tools. */
	private static final Set<String> NON_FEATURE_PACKAGES = Set.of("platform", "api", "boot", "tools");

	/** Packages allowed to use the JAX-RS client API (jakarta.ws.rs.client..): outgoing HTTP calls. */
	private static final String[] CLIENT_USERS = {
		ROOT + "feature.hook..", ROOT + "feature.vault..", ROOT + "feature.access..", ROOT + "api..",
	};

	// ---------------------------------------------------------------------
	// Rules on package names
	// ---------------------------------------------------------------------

	/** The building blocks (platform) only depend on themselves: on no feature, channel or composition root, present or future. */
	@ArchTest
	static final ArchRule PLATFORM_DOES_NOT_DEPEND_ON_FEATURES =
		noClasses().that().resideInAPackage(ROOT + "platform..")
			.should().dependOnClassesThat(DescribedPredicate.and(
				JavaClass.Predicates.resideInAPackage(ROOT.substring(0, ROOT.length() - 1) + ".."),
				DescribedPredicate.not(JavaClass.Predicates.resideInAPackage(ROOT + "platform.."))))
			.allowEmptyShould(true);

	/**
	 * The feature packages follow their layers ({@link #FEATURE_LAYERS}, {@link #SIDE_PACKAGE_USERS}): the absence
	 * of cycle alone would accept a new dependency which closes no cycle (e.g. aaa on inventory). The top level only
	 * holds the non-feature packages and the feature package, and a new feature must be added to the layers.
	 */
	@ArchTest
	static final ArchRule FEATURES_FOLLOW_THEIR_LAYERS =
		classes().should(new FeatureLayerCondition()).allowEmptyShould(true);

	@ArchTest
	static final ArchRule ONLY_BOOT_DEPENDS_ON_API = 
		noClasses().that().resideOutsideOfPackages(ROOT + "boot..", ROOT + "api..")
			.and().doNotHaveFullyQualifiedName(ROOT + "Netshot")
			.should().dependOnClassesThat().resideInAPackage(ROOT + "api..")
			.allowEmptyShould(true);

	/** The composition root hands the services to the API channels, which therefore never reach back to it. */
	@ArchTest
	static final ArchRule API_DOES_NOT_DEPEND_ON_BOOT = 
		noClasses().that().resideInAPackage(ROOT + "api..")
			.should().dependOnClassesThat().resideInAPackage(ROOT + "boot..")
			.allowEmptyShould(true);

	/** API channels are independent: each owns its DTOs, and they only share services and entities. */
	@ArchTest
	static final ArchRule REST_CHANNEL_DOES_NOT_DEPEND_ON_WEBHOOK_CHANNEL = 
		noClasses().that().resideInAPackage(ROOT + "api.rest..")
			.should().dependOnClassesThat().resideInAPackage(ROOT + "api.webhook..")
			.allowEmptyShould(true);

	@ArchTest
	static final ArchRule WEBHOOK_CHANNEL_DOES_NOT_DEPEND_ON_REST_CHANNEL = 
		noClasses().that().resideInAPackage(ROOT + "api.webhook..")
			.should().dependOnClassesThat().resideInAPackage(ROOT + "api.rest..")
			.allowEmptyShould(true);

	/**
	 * The versions of the REST API (api.rest.v0, api.rest.v1...) are independent: each can be removed without
	 * touching the others (only the REST server, in api.rest, knows all of them).
	 */
	@ArchTest
	static final ArchRule REST_API_VERSIONS_ARE_INDEPENDENT =
		slices().matching(ROOT + "api.rest.(*)..").namingSlices("REST API $1")
			.should().notDependOnEachOther()
			.allowEmptyShould(true);

	/**
	 * The legacy API (api.rest.v0) adapts its requests and answers to the use cases of the services, the ones of the
	 * v1 API: no service has a public method which only the legacy API uses, so that removing the legacy API (its
	 * packages) leaves no dead code in the services.
	 */
	@ArchTest
	static final ArchRule NO_SERVICE_METHOD_FOR_THE_LEGACY_API_ONLY =
		classes().that().haveSimpleNameEndingWith("Service").and().resideOutsideOfPackage(ROOT + "api..")
			.should(new ArchCondition<JavaClass>("have no public method used only by the legacy API (" + ROOT + "api.rest.v0)") {
				@Override
				public void check(JavaClass service, ConditionEvents events) {
					for (JavaMethod method : service.getMethods()) {
						if (!method.getModifiers().contains(JavaModifier.PUBLIC)) {
							continue;
						}
						// The calls and the method references
						Set<JavaClass> users = new HashSet<>();
						method.getAccessesToSelf().forEach(access -> users.add(access.getOriginOwner()));
						users.remove(service);
						if (!users.isEmpty() && users.stream().allMatch(user -> user.getPackageName().startsWith(ROOT + "api.rest.v0"))) {
							events.add(SimpleConditionEvent.violated(method, method.getFullName() + " is only used by the legacy API: "
								+ users.stream().map(JavaClass::getSimpleName).sorted().toList()));
						}
					}
				}
			})
			.allowEmptyShould(true);

	/** The components of the data access which aren't repositories, built by the composition root as the repositories. */
	private static final Set<String> DATA_ACCESS_COMPONENTS = Set.of("DeviceReads", "CredentialSetAssembler", "BinaryFileStorage");

	/**
	 * The repositories (and the other components of the data access) are built once, by the composition root, and
	 * handed to the classes using them by constructor: no other class creates one (the command line tools take them
	 * from the wiring too).
	 */
	@ArchTest
	static final ArchRule REPOSITORIES_ARE_BUILT_BY_THE_COMPOSITION_ROOT =
		noClasses().that().resideOutsideOfPackage(ROOT + "boot..")
			.should().callConstructorWhere(new DescribedPredicate<JavaConstructorCall>("the target is a repository or a data access component") {
				@Override
				public boolean test(JavaConstructorCall call) {
					JavaClass owner = call.getTargetOwner();
					return owner.getPackageName().startsWith(ROOT)
						&& (owner.getSimpleName().endsWith("Repository") || DATA_ACCESS_COMPONENTS.contains(owner.getSimpleName()));
				}
			})
			.allowEmptyShould(true);

	/**
	 * The use cases (the {@code *Service} classes which aren't background services, see
	 * {@link #SERVICES_ARE_BUILT_BY_THE_COMPOSITION_ROOT}) are built once, by the composition root, and handed to
	 * the classes using them by constructor (the REST resources by injection).
	 */
	@ArchTest
	static final ArchRule USE_CASES_ARE_BUILT_BY_THE_COMPOSITION_ROOT =
		noClasses().that().resideOutsideOfPackage(ROOT + "boot..")
			.should().callConstructorWhere(new DescribedPredicate<JavaConstructorCall>("the target is a use case (*Service)") {
				@Override
				public boolean test(JavaConstructorCall call) {
					JavaClass owner = call.getTargetOwner();
					return owner.getPackageName().startsWith(ROOT) && owner.getSimpleName().endsWith("Service")
						&& !owner.isAssignableTo(ROOT + "platform.lifecycle.Service");
				}
			})
			.allowEmptyShould(true);

	/**
	 * Nothing depends on the entry point ({@code Netshot}: {@code main} and {@code agentmain}): the configuration
	 * is given by the composition root, the facts of the process by {@code platform.runtime}.
	 */
	@ArchTest
	static final ArchRule NOTHING_DEPENDS_ON_THE_ENTRY_POINT =
		noClasses().that().resideOutsideOfPackage(ROOT.substring(0, ROOT.length() - 1))
			.should().dependOnClassesThat().haveFullyQualifiedName(ROOT + "Netshot")
			.allowEmptyShould(true);

	/**
	 * No static access to the application: no static field holds the configuration, the object graph, the services
	 * or the repositories (a static final reference to a mutable store is global state too). They are given by
	 * constructor, from the composition root.
	 */
	@ArchTest
	static final ArchRule NO_STATIC_ACCESS_TO_THE_APPLICATION =
		fields().that().areStatic()
			.should(new ArchCondition<JavaField>("not hold the configuration, the object graph, a service or a repository") {
				@Override
				public void check(JavaField field, ConditionEvents events) {
					JavaClass type = field.getRawType();
					boolean graph = type.isAssignableTo(ROOT + "platform.config.ConfigStore")
						|| type.isAssignableTo(ROOT + "platform.config.Config")
						|| type.isAssignableTo(ROOT + "boot.Wiring")
						|| type.isAssignableTo(ROOT + "boot.Application")
						|| type.isAssignableTo(ROOT + "platform.lifecycle.ServiceManager")
						|| type.isAssignableTo(ROOT + "platform.lifecycle.Service")
						|| type.getPackageName().startsWith(ROOT) && type.getSimpleName().endsWith("Repository");
					if (graph) {
						events.add(SimpleConditionEvent.violated(field, "%s is a static field of type %s"
							.formatted(field.getFullName(), type.getName())));
					}
				}
			})
			.allowEmptyShould(true);

	/**
	 * The dependency injection container of Jersey (HK2) stays in the REST layer: the composition root gives the
	 * REST server its {@code RestDependencies}, a plain record.
	 */
	@ArchTest
	static final ArchRule HK2_ONLY_IN_THE_REST_LAYER =
		noClasses().that().resideOutsideOfPackage(ROOT + "api.rest..")
			.should().dependOnClassesThat().resideInAPackage("org.glassfish.hk2..")
			.allowEmptyShould(true);

	/**
	 * Only the services listen to the changes of the configuration (they start listening when started, and stop when
	 * stopped), and the bootstrap (the logging); the other long-lived objects hold bindings.
	 */
	@ArchTest
	static final ArchRule CONFIGURATION_LISTENERS_ARE_SERVICES =
		noClasses().that().resideOutsideOfPackage(ROOT + "boot..")
			.and().doNotImplement(ROOT + "platform.lifecycle.Service")
			.should().callMethod(ROOT + "platform.config.ConfigStore", "addListener", "java.util.function.Consumer")
			.allowEmptyShould(true);

	/**
	 * Only the entry point, the command line tools and the composition root itself use the composition root
	 * ({@code boot}): the other classes receive what they need by constructor.
	 */
	@ArchTest
	static final ArchRule ONLY_THE_ENTRY_POINTS_USE_THE_COMPOSITION_ROOT =
		noClasses().that().resideOutsideOfPackages(ROOT + "boot..", ROOT + "tools..")
			.and().resideOutsideOfPackage(ROOT.substring(0, ROOT.length() - 1))
			.should().dependOnClassesThat().resideInAPackage(ROOT + "boot..")
			.allowEmptyShould(true);

	/**
	 * The services (the long-running components, with a lifecycle) are built once, by the composition root, which
	 * registers them in the service manager: no other class creates one (but the service itself, in a factory).
	 */
	@ArchTest
	static final ArchRule SERVICES_ARE_BUILT_BY_THE_COMPOSITION_ROOT =
		classes().that().resideOutsideOfPackage(ROOT + "boot..")
			.should(new ArchCondition<JavaClass>("not create a service") {
				@Override
				public void check(JavaClass javaClass, ConditionEvents events) {
					for (JavaConstructorCall call : javaClass.getConstructorCallsFromSelf()) {
						JavaClass target = call.getTargetOwner();
						if (target.isAssignableTo(ROOT + "platform.lifecycle.Service") && !target.isAssignableFrom(javaClass.getName())
							&& !javaClass.isAssignableTo(target.getName())) {
							events.add(SimpleConditionEvent.violated(call, call.getDescription()));
						}
					}
				}
			})
			.allowEmptyShould(true);

	/** The API channels call the services: they never reach the database (only the pagination window crosses). */
	@ArchTest
	static final ArchRule API_DOES_NOT_USE_THE_DATABASE = 
		noClasses().that().resideInAPackage(ROOT + "api..")
			.should().dependOnClassesThat(
				DescribedPredicate.or(
					JavaClass.Predicates.resideInAPackage("org.jooq.."),
					DescribedPredicate.and(
						JavaClass.Predicates.resideInAPackage(ROOT + "platform.database.."),
						DescribedPredicate.not(JavaClass.Predicates.equivalentTo(net.netshot.netshot.platform.database.Page.class)))))
			.allowEmptyShould(true);

	// ---------------------------------------------------------------------
	// Rules independent of package names (entities, JAX-RS, cycles)
	// ---------------------------------------------------------------------

	/** The serialization views and the XML bindings belong to the API channels and to the cluster wire format. */
	@ArchTest
	static final ArchRule SERIALIZATION_ANNOTATIONS_ONLY_IN_CHANNELS = 
		noClasses().that().resideOutsideOfPackages(ROOT + "api..", ROOT + "feature.cluster..", ROOT + "platform.rest..")
			.should().dependOnClassesThat().haveFullyQualifiedName("com.fasterxml.jackson.annotation.JsonView")
			.orShould().dependOnClassesThat().resideInAPackage("jakarta.xml.bind.annotation..")
			.allowEmptyShould(true);

	/**
	 * Server-side JAX-RS (annotations such as @Path and @GET, the container filters, the ext providers...) stays in the
	 * REST layer. What the outgoing calls use is allowed everywhere the next rule allows it: the client API, the
	 * {@code core} types (Response, MediaType, Form...) and the ProcessingException the client throws.
	 */
	@ArchTest
	static final ArchRule JAX_RS_SERVER_API_ONLY_IN_REST_LAYER = 
		noClasses().that().resideOutsideOfPackages(ROOT + "api..", ROOT + "platform.rest..")
			.should().dependOnClassesThat(
				DescribedPredicate.and(
					JavaClass.Predicates.resideInAPackage("jakarta.ws.rs.."),
					DescribedPredicate.not(JavaClass.Predicates.resideInAPackage("jakarta.ws.rs.client..")),
					DescribedPredicate.not(JavaClass.Predicates.resideInAPackage("jakarta.ws.rs.core..")),
					DescribedPredicate.not(JavaClass.Predicates.equivalentTo(jakarta.ws.rs.ProcessingException.class))))
			.allowEmptyShould(true);

	@ArchTest
	static final ArchRule JAX_RS_CLIENT_API_ONLY_FOR_OUTGOING_CALLS = 
		noClasses().that().resideOutsideOfPackages(CLIENT_USERS)
			.should().dependOnClassesThat(
				DescribedPredicate.or(
					JavaClass.Predicates.resideInAPackage("jakarta.ws.rs.client.."),
					JavaClass.Predicates.resideInAPackage("jakarta.ws.rs.core.."),
					JavaClass.Predicates.equivalentTo(jakarta.ws.rs.ProcessingException.class)))
			.allowEmptyShould(true);

	/**
	 * The v1 classes injected by their constructor are the resources (found by Jersey), the JAX-RS providers
	 * (registered by V1Application) and the helpers of the resources, marked V1Component to be found and bound by
	 * V1Application: an unmarked helper would only fail when a request needs it.
	 */
	@ArchTest
	static final ArchRule V1_INJECTED_HELPERS_ARE_COMPONENTS =
		classes().that().resideInAPackage(ROOT + "api.rest.v1..")
			.and(new DescribedPredicate<JavaClass>("have an @Inject constructor, and are neither a resource nor a JAX-RS provider") {
				@Override
				public boolean test(JavaClass javaClass) {
					return javaClass.getConstructors().stream().anyMatch(constructor -> constructor.isAnnotatedWith(jakarta.inject.Inject.class))
						&& !javaClass.isAnnotatedWith(jakarta.ws.rs.Path.class)
						&& javaClass.getAllRawInterfaces().stream().noneMatch(type -> type.getPackageName().startsWith("jakarta.ws.rs"));
				}
			})
			.should().beAnnotatedWith(ROOT + "api.rest.v1.V1Component");

	/** The V1Component classes are in the v1 API (the scan of V1Application finds them there only), and are no resources. */
	@ArchTest
	static final ArchRule V1_COMPONENTS_IN_V1_API =
		classes().that().areAnnotatedWith(ROOT + "api.rest.v1.V1Component")
			.should().resideInAPackage(ROOT + "api.rest.v1..")
			.andShould().notBeAnnotatedWith(jakarta.ws.rs.Path.class);

	/**
	 * The configuration is read through the declared settings ({@code Config.get(Setting)}), never by key, so that each
	 * setting is declared once (type, default, range, reload mode), checked and documented (see SettingCatalogScanTest).
	 * The database migrations, run before the features are loaded, may read a setting declared by a feature.
	 */
	@ArchTest
	static final ArchRule CONFIGURATION_READ_THROUGH_SETTINGS =
		noClasses().that().resideOutsideOfPackage(ROOT + "platform.config..")
			.and().resideOutsideOfPackage(ROOT + "platform.database.migrator..")
			.should().callMethodWhere(new DescribedPredicate<JavaMethodCall>("read a configuration item by key") {
				@Override
				public boolean test(JavaMethodCall call) {
					return call.getTargetOwner().isEquivalentTo(net.netshot.netshot.platform.config.Config.class)
						&& !call.getTarget().getRawParameterTypes().isEmpty()
						&& call.getTarget().getRawParameterTypes().get(0).isEquivalentTo(String.class);
				}
			})
			.allowEmptyShould(true);

	/** Packages allowed to create threads directly: the thread factory, and the shutdown hook. */
	private static final String[] THREAD_CREATORS = {
		ROOT + "platform.concurrent..", ROOT + "platform.lifecycle..",
	};

	/** The threads are created by executors, through the named thread factory (platform.concurrent): no class extends Thread. */
	@ArchTest
	static final ArchRule NO_THREAD_SUBCLASS =
		noClasses().should().beAssignableTo(Thread.class)
			.allowEmptyShould(true);

	/** Threads aren't created directly, but by the executors of the components (named thread factory). */
	@ArchTest
	static final ArchRule NO_DIRECT_THREAD_CREATION =
		noClasses().that().resideOutsideOfPackages(THREAD_CREATORS)
			.should().callConstructorWhere(new DescribedPredicate<JavaConstructorCall>("create a thread") {
				@Override
				public boolean test(JavaConstructorCall call) {
					return call.getTargetOwner().isAssignableTo(Thread.class);
				}
			})
			.allowEmptyShould(true);

	/** The executors are given the named thread factory (the default factory makes anonymous, non-daemon threads). */
	@ArchTest
	static final ArchRule EXECUTORS_USE_NAMED_THREADS =
		noClasses().should().callMethodWhere(new DescribedPredicate<JavaMethodCall>("create an executor with the default thread factory") {
			@Override
			public boolean test(JavaMethodCall call) {
				return call.getTargetOwner().isEquivalentTo(java.util.concurrent.Executors.class)
					&& call.getName().startsWith("new")
					&& call.getTarget().getRawParameterTypes().stream()
						.noneMatch(type -> type.isAssignableTo(java.util.concurrent.ThreadFactory.class));
			}
		})
		.allowEmptyShould(true);

	/**
	 * No mutable static state: the long-lived objects (services, clients, caches) are instances built by the wiring,
	 * and the values read once are held by lazily initialized holder classes. The exception is the
	 * {@code Instrumentation} handed by the JVM to the static agent entry point ({@code Netshot.agentmain}, kept by
	 * {@code AgentInstrumentation}).
	 */
	@ArchTest
	static final ArchRule STATIC_FIELDS_ARE_FINAL =
		fields().that().areStatic()
			.and().doNotHaveFullName(ROOT + "platform.runtime.AgentInstrumentation.instrumentation")
			.should().beFinal().allowEmptyShould(true);

	/**
	 * The v1 mappers are singletons bound by {@code V1Application} and injected into the resources, which receive
	 * by constructor the paths of the v1 objects ({@code V1Links}) and the other mappers they use: they have no
	 * static method (the v0 mappers, frozen, keep theirs).
	 */
	@ArchTest
	static final ArchRule V1_MAPPERS_ARE_INJECTED_INSTANCES =
		methods().that().areDeclaredInClassesThat().resideInAPackage(ROOT + "api.rest.v1.*..")
			.and().areDeclaredInClassesThat().haveSimpleNameEndingWith("Mapper")
			.and().doNotHaveModifier(JavaModifier.SYNTHETIC)
			.should().notBeStatic().allowEmptyShould(true);

	/**
	 * No cycles between slices (the top-level packages, and each feature of the feature package: see sliceOf). Unlike ArchUnit's own
	 * slices().beFreeOfCycles(), which reports an arbitrary subset of the cycles, this rule reports each
	 * class-to-class dependency crossing two slices that are part of the same cycle: the dependencies to cut.
	 */
	@ArchTest
	static final ArchRule NO_CYCLES_BETWEEN_FEATURE_SLICES =
		classes().should(new SliceCycleCondition()).allowEmptyShould(true);

	/**
	 * Gets the slice of a class: its top-level package, or the feature package for a class of
	 * {@code feature.<name>} (each feature is its own slice, not the whole {@code feature} package).
	 *
	 * @param javaClass the class
	 * @return the name of the slice, null for a class out of the root package
	 */
	private static String sliceOf(JavaClass javaClass) {
		String name = javaClass.getPackageName();
		if (!name.startsWith(ROOT)) {
			return null;
		}
		String rest = name.substring(ROOT.length());
		if (rest.startsWith(FEATURE_PACKAGE + ".")) {
			rest = rest.substring(FEATURE_PACKAGE.length() + 1);
		}
		int dot = rest.indexOf('.');
		return dot < 0 ? rest : rest.substring(0, dot);
	}

	private static class SliceCycleCondition extends ArchCondition<JavaClass> {
		private final Map<String, Set<String>> reachable = new HashMap<>();

		SliceCycleCondition() {
			super("not depend on a class of another top-level slice involved in a dependency cycle with its own slice");
		}

		@Override
		public void init(Collection<JavaClass> allObjects) {
			reachable.clear();
			for (JavaClass c : allObjects) {
				String from = sliceOf(c);
				if (from == null) {
					continue;
				}
				for (Dependency d : c.getDirectDependenciesFromSelf()) {
					String to = sliceOf(d.getTargetClass());
					if (to != null && !to.equals(from)) {
						reachable.computeIfAbsent(from, _ -> new HashSet<>()).add(to);
					}
				}
			}
			// Transitive closure (few slices)
			boolean changed = true;
			while (changed) {
				changed = false;
				for (Set<String> targets : reachable.values()) {
					for (String t : new ArrayList<>(targets)) {
						if (targets.addAll(reachable.getOrDefault(t, Set.of()))) {
							changed = true;
						}
					}
				}
			}
		}

		@Override
		public void check(JavaClass item, ConditionEvents events) {
			String from = sliceOf(item);
			if (from == null) {
				return;
			}
			Set<String> seen = new HashSet<>();
			for (Dependency d : item.getDirectDependenciesFromSelf()) {
				String to = sliceOf(d.getTargetClass());
				if (to == null || to.equals(from) || !reachable.getOrDefault(to, Set.of()).contains(from)) {
					continue;
				}
				if (seen.add(d.getTargetClass().getName())) {
					events.add(SimpleConditionEvent.violated(item, String.format(
						"Class <%s> (slice %s) depends on <%s> (slice %s) which is part of a dependency cycle",
						item.getName(), from, d.getTargetClass().getName(), to)));
				}
			}
		}
	}

	/**
	 * Checks that the feature packages depend only on the feature packages below them ({@link #FEATURE_LAYERS}), on
	 * the side packages they may use ({@link #SIDE_PACKAGE_USERS}) and on platform; that the top level only holds the
	 * non-feature packages ({@link #NON_FEATURE_PACKAGES}) and the feature package; and that every feature is classified.
	 */
	private static class FeatureLayerCondition extends ArchCondition<JavaClass> {

		/** The layer of each layered package, from 0 (the bottom). */
		private final Map<String, Integer> layers = new HashMap<>();

		FeatureLayerCondition() {
			super("depend only on the feature packages of the layers below, and on the side packages they may use");
			for (int i = 0; i < FEATURE_LAYERS.size(); i++) {
				for (String name : FEATURE_LAYERS.get(i)) {
					this.layers.put(name, i);
				}
			}
		}

		private boolean isFeature(String slice) {
			return this.layers.containsKey(slice) || SIDE_PACKAGE_USERS.containsKey(slice);
		}

		private boolean mayDependOn(String from, String to) {
			if (to.equals("platform")) {
				return true;
			}
			if (SIDE_PACKAGE_USERS.containsKey(to)) {
				return SIDE_PACKAGE_USERS.get(to).contains(from);
			}
			Integer fromLayer = this.layers.get(from);
			Integer toLayer = this.layers.get(to);
			return fromLayer != null && toLayer != null && toLayer < fromLayer;
		}

		/**
		 * Gets what a feature package may depend on, for the messages.
		 *
		 * @param from the feature package
		 * @return the packages it may depend on
		 */
		private List<String> allowed(String from) {
			List<String> allowed = new ArrayList<>(List.of("platform"));
			FEATURE_LAYERS.stream().flatMap(List::stream).filter(to -> this.mayDependOn(from, to)).forEach(allowed::add);
			SIDE_PACKAGE_USERS.keySet().stream().sorted().filter(to -> this.mayDependOn(from, to)).forEach(allowed::add);
			return allowed;
		}

		@Override
		public void check(JavaClass item, ConditionEvents events) {
			String name = item.getPackageName();
			if (!name.startsWith(ROOT)) {
				return;
			}
			String rest = name.substring(ROOT.length());
			String topLevel = rest.contains(".") ? rest.substring(0, rest.indexOf('.')) : rest;
			if (NON_FEATURE_PACKAGES.contains(topLevel)) {
				return;
			}
			if (!topLevel.equals(FEATURE_PACKAGE) || !rest.contains(".")) {
				events.add(SimpleConditionEvent.violated(item, String.format(
					"Class <%s> is in the package %s%s: the top-level packages are %s and %s, and a feature goes in %s%s.<name>",
					item.getName(), ROOT, rest, NON_FEATURE_PACKAGES.stream().sorted().toList(), FEATURE_PACKAGE, ROOT, FEATURE_PACKAGE)));
				return;
			}
			String from = sliceOf(item);
			if (!this.isFeature(from)) {
				events.add(SimpleConditionEvent.violated(item, String.format(
					"Class <%s> is in the feature package %s, which isn't in the feature layers of ArchitectureTest", item.getName(), from)));
				return;
			}
			Set<String> seen = new HashSet<>();
			for (Dependency d : item.getDirectDependenciesFromSelf()) {
				String to = sliceOf(d.getTargetClass());
				if (to == null || to.equals(from) || this.mayDependOn(from, to)) {
					continue;
				}
				if (seen.add(d.getTargetClass().getName())) {
					events.add(SimpleConditionEvent.violated(item, String.format(
						"Class <%s> (%s) depends on <%s> (%s): %s may only depend on %s",
						item.getName(), from, d.getTargetClass().getName(), to, from, this.allowed(from))));
				}
			}
		}
	}

	private ArchitectureTest() {
	}
}
