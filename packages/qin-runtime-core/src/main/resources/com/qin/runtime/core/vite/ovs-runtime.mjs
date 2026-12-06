// Browser runtime from ovsjs/ovs/ovs-runtime, paired with Qin OVS compilation.
/*!
MIT License

Copyright (c) 2025 alamhubb

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
*/
import { defineComponent, h, isRef, markRaw, unref } from "vue";

//#region src/defineOvsComponent.ts
function isDefineComponent$1(value) {
	if (!value) return false;
	if (typeof value !== "object" && typeof value !== "function") return false;
	const v = value;
	return "render" in v || "setup" in v || v.__isOvsComponent === true;
}
/**
* 统一 Props 处理
*/
function unifyProps(props, attrs, slots) {
	return {
		...attrs,
		...props,
		get children() {
			return slots.default ? slots.default() : void 0;
		}
	};
}
/**
* 复制组件属性到 Callable 函数
*/
function copyComponentProperties(callable, component) {
	const readOnlyProps = new Set([
		"name",
		"length",
		"prototype",
		"caller",
		"arguments"
	]);
	Object.keys(component).forEach((key) => {
		if (!readOnlyProps.has(key)) callable[key] = component[key];
	});
	const proto = Object.getPrototypeOf(component);
	if (proto && proto !== Object.prototype) Object.getOwnPropertyNames(proto).forEach((key) => {
		if (key !== "constructor" && !readOnlyProps.has(key)) try {
			callable[key] = component[key];
		} catch (e) {}
	});
	callable.__isOvsComponent = true;
	callable.__vueComponent = component;
	if (component.setup) callable.setup = component.setup;
	if (component.render) callable.render = component.render;
}
/**
* 将 children 转换为 VNode 数组
*/
function mapChildrenToVNodes$1(children) {
	if (children == null) return void 0;
	if (Array.isArray(children)) return children.map(mapChildrenToVNodes$1);
	if (typeof children === "object" && children.__v_isVNode) return children;
	if (isDefineComponent$1(children)) return h(children.__vueComponent || children);
	return children;
}
/**
* 创建组件 VNode
*/
function createComponentVNodeNew$1(componentFn, props = {}, children = null) {
	const mappedChildren = mapChildrenToVNodes$1(children);
	return h(componentFn, props, mappedChildren != null ? { default: () => mappedChildren } : void 0);
}
/**
* 创建 Callable 函数
*/
function createCallable(rawComponent) {
	function callable(props, context) {
		if (Array.isArray(context)) return createComponentVNodeNew$1(rawComponent, props, context);
		if (context && context.slots) return h(rawComponent, props, context.slots);
		return h(rawComponent, props, context);
	}
	return callable;
}
/**
* 定义 OVS 组件
*
* @param factory - 组件工厂函数，接收 props，返回渲染函数
* @returns 可调用的 OVS 组件
*
* @example
* @example
* ```typescript
* const MyComponent = defineOvsComponent((props) => {
*   const count = ref(0)
*   const content = $OvsHtmlTag.div({}, [count.value])
*   return content  // 直接返回 VNode，自动包装
* })
* ```
*/
function defineOvsComponent(factory) {
	const component = defineComponent((props, { slots, attrs }) => {
		return () => factory(unifyProps(props, attrs, slots));
	});
	component.__isOvsComponent = true;
	const callable = createCallable(markRaw(component));
	copyComponentProperties(callable, component);
	return markRaw(callable);
}
const ReactiveExpression = defineComponent({
	props: { getter: {
		type: Function,
		required: true
	} },
	setup(props) {
		return () => props.getter();
	}
});
/**
* 定义响应式表达式
* 将简单的 getter 包装为响应式组件
*
* @param getter - 返回响应式值的 getter 函数
* @returns 响应式 VNode
*
* @example
* ```typescript
* const count = ref(0)
* h(defineReactiveExpression(() => count.value))
* ```
*/
function defineReactiveExpression(getter) {
	return h(ReactiveExpression, { getter });
}

//#endregion
//#region src/core.ts
function isDefineComponent(value) {
	if (!value) return false;
	if (typeof value !== "object" && typeof value !== "function") return false;
	const v = value;
	return "render" in v || "setup" in v || v.__isOvsComponent === true;
}
function mapChildrenToVNodes(children) {
	if (children == null) return void 0;
	if (isRef(children)) return mapChildrenToVNodes(unref(children));
	if (Array.isArray(children)) return children.map(mapChildrenToVNodes);
	if (typeof children === "object" && children.__v_isVNode) return children;
	if (isDefineComponent(children)) return h(children.__vueComponent || children);
	return children;
}
/**
* 创建组件 VNode
*/
function createComponentVNodeNew(componentFn, props = {}, children = null) {
	const mappedChildren = mapChildrenToVNodes(children);
	return h(componentFn, props, mappedChildren != null ? { default: () => mappedChildren } : void 0);
}
/**
* 创建元素 VNode
*/
function createElementVNode(type, props = {}, children = null) {
	return h(type, props, mapChildrenToVNodes(children));
}

//#endregion
//#region src/elements.ts
/**
* HTML 元素命名空间
*
* 使用 $OvsHtmlTag.div() 避免与用户变量冲突
*/
function createElement(tag) {
	return (props, children) => createElementVNode(tag, props, children);
}
/**
* HTML 标签命名空间
* 使用方式: $OvsHtmlTag.div({ class: 'x' }, [...])
*/
const $OvsHtmlTag = {
	html: createElement("html"),
	head: createElement("head"),
	body: createElement("body"),
	title: createElement("title"),
	meta: createElement("meta"),
	link: createElement("link"),
	style: createElement("style"),
	script: createElement("script"),
	div: createElement("div"),
	span: createElement("span"),
	p: createElement("p"),
	section: createElement("section"),
	article: createElement("article"),
	aside: createElement("aside"),
	header: createElement("header"),
	footer: createElement("footer"),
	nav: createElement("nav"),
	main: createElement("main"),
	h1: createElement("h1"),
	h2: createElement("h2"),
	h3: createElement("h3"),
	h4: createElement("h4"),
	h5: createElement("h5"),
	h6: createElement("h6"),
	strong: createElement("strong"),
	em: createElement("em"),
	b: createElement("b"),
	i: createElement("i"),
	u: createElement("u"),
	small: createElement("small"),
	code: createElement("code"),
	pre: createElement("pre"),
	blockquote: createElement("blockquote"),
	br: createElement("br"),
	hr: createElement("hr"),
	ul: createElement("ul"),
	ol: createElement("ol"),
	li: createElement("li"),
	dl: createElement("dl"),
	dt: createElement("dt"),
	dd: createElement("dd"),
	table: createElement("table"),
	thead: createElement("thead"),
	tbody: createElement("tbody"),
	tfoot: createElement("tfoot"),
	tr: createElement("tr"),
	th: createElement("th"),
	td: createElement("td"),
	caption: createElement("caption"),
	colgroup: createElement("colgroup"),
	col: createElement("col"),
	form: createElement("form"),
	input: createElement("input"),
	textarea: createElement("textarea"),
	button: createElement("button"),
	select: createElement("select"),
	option: createElement("option"),
	optgroup: createElement("optgroup"),
	label: createElement("label"),
	fieldset: createElement("fieldset"),
	legend: createElement("legend"),
	img: createElement("img"),
	video: createElement("video"),
	audio: createElement("audio"),
	source: createElement("source"),
	track: createElement("track"),
	canvas: createElement("canvas"),
	svg: createElement("svg"),
	polyline: createElement("polyline"),
	a: createElement("a"),
	iframe: createElement("iframe"),
	object: createElement("object"),
	embed: createElement("embed"),
	details: createElement("details"),
	summary: createElement("summary"),
	dialog: createElement("dialog"),
	progress: createElement("progress"),
	meter: createElement("meter"),
	output: createElement("output"),
	mark: createElement("mark"),
	time: createElement("time"),
	address: createElement("address"),
	figure: createElement("figure"),
	figcaption: createElement("figcaption"),
	cite: createElement("cite"),
	q: createElement("q"),
	abbr: createElement("abbr"),
	dfn: createElement("dfn"),
	kbd: createElement("kbd"),
	samp: createElement("samp"),
	var: createElement("var"),
	sup: createElement("sup"),
	sub: createElement("sub")
};

function $qinDecorateExport(initialValue, decorators, info) {
	const metadata = {};
	const ctx = {
		kind: info.kind,
		name: info.name,
		file: info.file,
		metadata
	};
	let current = initialValue;
	for (let i = decorators.length - 1; i >= 0; i--) {
		const dec = decorators[i];
		if (typeof dec === "function") {
			const next = dec(current, ctx);
			if (next !== void 0) current = next;
		}
	}
	if (current !== null && (typeof current === "object" || typeof current === "function")) {
		try {
			Object.defineProperty(current, Symbol.for("qin.metadata"), { value: metadata, configurable: true });
		} catch {}
	}
	return current;
}

//#endregion
export { $OvsHtmlTag, $qinDecorateExport, createComponentVNodeNew, createElementVNode, defineOvsComponent, defineReactiveExpression, mapChildrenToVNodes };
